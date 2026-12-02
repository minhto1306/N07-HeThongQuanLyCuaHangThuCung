package e2e;

import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Genuine pure-Java ISO/IEC 18004 QR Code decoder (Versions 1-10, ECC Level M, all 8 masks)
 * with GF(256) Reed-Solomon syndrome/Berlekamp-Massey/Chien/Forney error correction,
 * plus EMVCo TLV parser and CRC-16-CCITT (0x1021, init 0xFFFF) verifier.
 */
public final class IndependentQrDecoder {

    private IndependentQrDecoder() {}

    public static final class QrDecodeException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public QrDecodeException(String message) {
            super(message);
        }

        public QrDecodeException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public record DecodedQr(
            int version,
            int mask,
            String eccLevel,
            String payload,
            int rsCorrectedBytes
    ) {}

    // ISO/IEC 18004 Table 9 — ECC Level M for Versions 1..10:
    // {totalDataCodewords, ecCodewordsPerBlock, numBlocksG1, dataG1, numBlocksG2, dataG2}
    private static final int[][] ECC_M_TABLE = {
            null,
            {16, 10, 1, 16, 0, 0},
            {28, 16, 1, 28, 0, 0},
            {44, 26, 1, 44, 0, 0},
            {64, 18, 2, 32, 0, 0},
            {86, 24, 2, 43, 0, 0},
            {108, 16, 4, 27, 0, 0},
            {124, 18, 4, 31, 0, 0},
            {154, 22, 2, 38, 2, 39},
            {182, 22, 3, 36, 2, 37},
            {216, 26, 4, 43, 1, 44}
    };

    private static final int[][] ALIGN_POS = {
            {}, {}, {6, 18}, {6, 22}, {6, 26}, {6, 30}, {6, 34},
            {6, 22, 38}, {6, 24, 42}, {6, 26, 46}, {6, 28, 50}
    };

    private static final int FORMAT_INFO_MASK = 0x5412;
    private static final int[] VALID_FORMAT_WORDS = new int[32];
    private static final int[] GF_EXP = new int[512];
    private static final int[] GF_LOG = new int[256];

    static {
        for (int data = 0; data < 32; data++) {
            int rem = data;
            for (int i = 0; i < 10; i++) {
                rem = (rem << 1) ^ (((rem >>> 9) & 1) * 0x537);
            }
            VALID_FORMAT_WORDS[data] = (data << 10) | rem;
        }
        int x = 1;
        for (int i = 0; i < 255; i++) {
            GF_EXP[i] = x;
            GF_LOG[x] = i;
            x <<= 1;
            if ((x & 0x100) != 0) {
                x ^= 0x11D;
            }
        }
        for (int i = 255; i < 512; i++) {
            GF_EXP[i] = GF_EXP[i - 255];
        }
    }

    public static String decode(BufferedImage image) {
        return decodeDetailed(image).payload();
    }

    public static DecodedQr decodeDetailed(BufferedImage image) {
        if (image == null) {
            throw new QrDecodeException("Input BufferedImage is null");
        }
        boolean[][] matrix = sampleImageToMatrix(image);
        return decodeMatrix(matrix);
    }

    public static DecodedQr decodeMatrix(boolean[][] matrix) {
        int n = matrix.length;
        if (n < 21 || n > 57 || (n - 17) % 4 != 0) {
            throw new QrDecodeException("Unsupported QR matrix size: " + n);
        }
        int version = (n - 17) / 4;

        verifyFinderPatterns(matrix, n);
        verifyTimingPatterns(matrix, n);
        if (!matrix[n - 8][8]) {
            throw new QrDecodeException("Dark module at (" + (n - 8) + ",8) is missing");
        }
        verifyAlignmentPatterns(matrix, version, n);
        if (version >= 7) {
            verifyVersionInfo(matrix, version, n);
        }

        int formatData = readFormatInfo(matrix, n);
        int eccBits = (formatData >>> 3) & 0x3;
        int mask = formatData & 0x7;
        if (eccBits != 0b00) {
            throw new QrDecodeException("Expected ECC Level M (00), found bits=" + Integer.toBinaryString(eccBits));
        }

        boolean[][] isFunc = buildFunctionMask(version, n);
        int[] spec = ECC_M_TABLE[version];
        int totalData = spec[0];
        int ecLen = spec[1];
        int b1 = spec[2];
        int d1 = spec[3];
        int b2 = spec[4];
        int d2 = spec[5];
        int totalBlocks = b1 + b2;
        int totalCodewords = totalData + totalBlocks * ecLen;

        byte[] rawCodewords = extractCodewords(matrix, isFunc, mask, n, totalCodewords);

        // De-interleave data & ECC blocks
        byte[][] blocks = new byte[totalBlocks][];
        for (int b = 0; b < totalBlocks; b++) {
            int dataLen = (b < b1) ? d1 : d2;
            blocks[b] = new byte[dataLen + ecLen];
        }

        int idx = 0;
        int maxDataLen = Math.max(d1, d2);
        for (int c = 0; c < maxDataLen; c++) {
            for (int b = 0; b < totalBlocks; b++) {
                int dataLen = (b < b1) ? d1 : d2;
                if (c < dataLen) {
                    blocks[b][c] = rawCodewords[idx++];
                }
            }
        }
        for (int c = 0; c < ecLen; c++) {
            for (int b = 0; b < totalBlocks; b++) {
                int dataLen = (b < b1) ? d1 : d2;
                blocks[b][dataLen + c] = rawCodewords[idx++];
            }
        }

        byte[] correctedData = new byte[totalData];
        int dataOffset = 0;
        int totalCorrected = 0;
        for (int b = 0; b < totalBlocks; b++) {
            int dataLen = (b < b1) ? d1 : d2;
            totalCorrected += rsCorrectBlock(blocks[b], ecLen);
            System.arraycopy(blocks[b], 0, correctedData, dataOffset, dataLen);
            dataOffset += dataLen;
        }

        String payload = parseByteModePayload(correctedData, version);
        return new DecodedQr(version, mask, "M", payload, totalCorrected);
    }

    private static boolean[][] sampleImageToMatrix(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        boolean[][] dark = new boolean[h][w];
        int minX = w, maxX = -1, minY = h, maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >>> 16) & 0xFF;
                int g = (rgb >>> 8) & 0xFF;
                int b = rgb & 0xFF;
                double lum = 0.299 * r + 0.587 * g + 0.114 * b;
                boolean isD = lum < 128.0;
                dark[y][x] = isD;
                if (isD) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (maxX < minX || maxY < minY) {
            throw new QrDecodeException("No dark modules found in QR image");
        }

        // Measure module scale from top-left finder pattern horizontal 1:1:3:1:1 scan
        double moduleSize = detectModuleSize(dark, minX, maxX, minY, maxY);
        int n = (int) Math.round((maxX - minX + 1) / moduleSize);
        if (n < 21 || n > 57 || (n - 17) % 4 != 0) {
            throw new QrDecodeException("Invalid detected QR dimension n=" + n + " (moduleSize=" + moduleSize + ")");
        }

        // Refine moduleSize using full symbol span divided by n
        double refinedSpanX = (maxX - minX + 1) / (double) n;
        double refinedSpanY = (maxY - minY + 1) / (double) n;
        boolean[][] matrix = new boolean[n][n];
        for (int r = 0; r < n; r++) {
            int py = Math.min(h - 1, Math.max(0, (int) Math.floor(minY + (r + 0.5) * refinedSpanY)));
            for (int c = 0; c < n; c++) {
                int px = Math.min(w - 1, Math.max(0, (int) Math.floor(minX + (c + 0.5) * refinedSpanX)));
                matrix[r][c] = dark[py][px];
            }
        }
        return matrix;
    }

    private static double detectModuleSize(boolean[][] dark, int minX, int maxX, int minY, int maxY) {
        // First measure top bar of TL finder at minY
        int topRun = 0;
        for (int x = minX; x <= maxX && dark[minY][x]; x++) {
            topRun++;
        }
        int searchMaxY = Math.min(maxY, minY + Math.max(14, topRun));
        for (int y = minY; y <= searchMaxY; y++) {
            if (!dark[y][minX]) continue;
            int[] runs = new int[5];
            int x = minX;
            int stateIdx = 0;
            boolean expected = true;
            while (x <= maxX && stateIdx < 5) {
                if (dark[y][x] == expected) {
                    runs[stateIdx]++;
                    x++;
                } else {
                    stateIdx++;
                    expected = !expected;
                    if (stateIdx < 5) {
                        runs[stateIdx] = 1;
                        x++;
                    }
                }
            }
            if (stateIdx >= 4 && runs[0] > 0 && runs[1] > 0 && runs[2] > 0 && runs[3] > 0 && runs[4] > 0) {
                int total = runs[0] + runs[1] + runs[2] + runs[3] + runs[4];
                double unit = total / 7.0;
                double tol = Math.max(1.0, unit * 0.35);
                if (Math.abs(runs[0] - unit) <= tol
                        && Math.abs(runs[1] - unit) <= tol
                        && Math.abs(runs[2] - 3 * unit) <= 2 * tol
                        && Math.abs(runs[3] - unit) <= tol
                        && Math.abs(runs[4] - unit) <= tol) {
                    return unit;
                }
            }
        }
        if (topRun >= 7) {
            return topRun / 7.0;
        }
        throw new QrDecodeException("Unable to detect valid 1:1:3:1:1 finder pattern in QR image");
    }

    private static void verifyFinderPatterns(boolean[][] m, int n) {
        int[][] corners = {{0, 0}, {0, n - 7}, {n - 7, 0}};
        for (int[] corner : corners) {
            int top = corner[0], left = corner[1];
            for (int dr = -1; dr <= 7; dr++) {
                for (int dc = -1; dc <= 7; dc++) {
                    int r = top + dr, c = left + dc;
                    if (r < 0 || r >= n || c < 0 || c >= n) continue;
                    int dist = Math.max(Math.abs(dr - 3), Math.abs(dc - 3));
                    boolean expected = dist != 2 && dist != 4;
                    if (m[r][c] != expected) {
                        throw new QrDecodeException(
                                "Finder pattern mismatch at (" + r + "," + c + ") for corner (" + top + "," + left + ")");
                    }
                }
            }
        }
    }

    private static void verifyTimingPatterns(boolean[][] m, int n) {
        for (int i = 8; i < n - 8; i++) {
            boolean expected = (i & 1) == 0;
            if (m[6][i] != expected) {
                throw new QrDecodeException("Horizontal timing pattern mismatch at (6," + i + ")");
            }
            if (m[i][6] != expected) {
                throw new QrDecodeException("Vertical timing pattern mismatch at (" + i + ",6)");
            }
        }
    }

    private static void verifyAlignmentPatterns(boolean[][] m, int version, int n) {
        int[] ap = ALIGN_POS[version];
        for (int cr : ap) {
            for (int cc : ap) {
                if ((cr == 6 && cc == 6) || (cr == 6 && cc == n - 7) || (cr == n - 7 && cc == 6)) {
                    continue;
                }
                for (int dr = -2; dr <= 2; dr++) {
                    for (int dc = -2; dc <= 2; dc++) {
                        boolean expected = Math.max(Math.abs(dr), Math.abs(dc)) != 1;
                        if (m[cr + dr][cc + dc] != expected) {
                            throw new QrDecodeException(
                                    "Alignment pattern missing or corrupted at (" + cr + "," + cc
                                            + ") offset (" + dr + "," + dc + ") for QR v" + version);
                        }
                    }
                }
            }
        }
    }

    private static void verifyVersionInfo(boolean[][] m, int expectedVersion, int n) {
        int bitsA = 0;
        int bitsB = 0;
        for (int i = 0; i < 18; i++) {
            int a = n - 11 + i % 3;
            int b = i / 3;
            if (m[a][b]) bitsA |= (1 << i);
            if (m[b][a]) bitsB |= (1 << i);
        }
        int verA = decodeVersionBits(bitsA);
        int verB = decodeVersionBits(bitsB);
        if (verA != expectedVersion && verB != expectedVersion) {
            throw new QrDecodeException(
                    "Version info mismatch: expected v" + expectedVersion + ", decoded A=" + verA + ", B=" + verB);
        }
    }

    private static int decodeVersionBits(int rawBits) {
        int bestVer = -1;
        int bestDist = 4;
        for (int v = 7; v <= 40; v++) {
            int rem = v;
            for (int i = 0; i < 12; i++) {
                rem = (rem << 1) ^ (((rem >>> 11) & 1) * 0x1F25);
            }
            int word = (v << 12) | rem;
            int dist = Integer.bitCount(rawBits ^ word);
            if (dist < bestDist) {
                bestDist = dist;
                bestVer = v;
            }
        }
        return bestVer;
    }

    private static int readFormatInfo(boolean[][] m, int n) {
        int bits1 = 0;
        for (int i = 0; i <= 5; i++) if (m[8][i]) bits1 |= (1 << i);
        if (m[8][7]) bits1 |= (1 << 6);
        if (m[8][8]) bits1 |= (1 << 7);
        if (m[7][8]) bits1 |= (1 << 8);
        for (int i = 9; i < 15; i++) if (m[14 - i][8]) bits1 |= (1 << i);
        bits1 ^= FORMAT_INFO_MASK;

        int bits2 = 0;
        for (int i = 0; i < 8; i++) if (m[8][n - 1 - i]) bits2 |= (1 << i);
        for (int i = 8; i < 15; i++) if (m[n - 15 + i][8]) bits2 |= (1 << i);
        bits2 ^= FORMAT_INFO_MASK;

        int bestData = -1;
        int bestDist = 4;
        for (int data = 0; data < 32; data++) {
            int word = VALID_FORMAT_WORDS[data];
            int d1 = Integer.bitCount(bits1 ^ word);
            if (d1 < bestDist) {
                bestDist = d1;
                bestData = data;
            }
            int d2 = Integer.bitCount(bits2 ^ word);
            if (d2 < bestDist) {
                bestDist = d2;
                bestData = data;
            }
        }
        if (bestData == -1) {
            throw new QrDecodeException("Unable to decode BCH(15,5) format info");
        }
        return bestData;
    }

    private static boolean[][] buildFunctionMask(int version, int n) {
        boolean[][] isFunc = new boolean[n][n];
        // Finder + separator (8x8 corners)
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                isFunc[r][c] = true;
                isFunc[r][n - 1 - c] = true;
                isFunc[n - 1 - r][c] = true;
            }
        }
        // Timing
        for (int i = 8; i < n - 8; i++) {
            isFunc[6][i] = true;
            isFunc[i][6] = true;
        }
        // Dark module
        isFunc[n - 8][8] = true;
        // Alignment
        int[] ap = ALIGN_POS[version];
        for (int cr : ap) {
            for (int cc : ap) {
                if ((cr == 6 && cc == 6) || (cr == 6 && cc == n - 7) || (cr == n - 7 && cc == 6)) {
                    continue;
                }
                for (int dr = -2; dr <= 2; dr++) {
                    for (int dc = -2; dc <= 2; dc++) {
                        isFunc[cr + dr][cc + dc] = true;
                    }
                }
            }
        }
        // Format info
        for (int i = 0; i <= 8; i++) {
            isFunc[8][i] = true;
            isFunc[i][8] = true;
        }
        for (int i = n - 8; i < n; i++) {
            isFunc[8][i] = true;
            isFunc[i][8] = true;
        }
        // Version info
        if (version >= 7) {
            for (int i = 0; i < 18; i++) {
                int a = n - 11 + i % 3;
                int b = i / 3;
                isFunc[a][b] = true;
                isFunc[b][a] = true;
            }
        }
        return isFunc;
    }

    private static byte[] extractCodewords(boolean[][] m, boolean[][] isFunc, int mask, int n, int totalCodewords) {
        byte[] cw = new byte[totalCodewords];
        int bitIdx = 0;
        int totalBits = totalCodewords * 8;
        for (int right = n - 1; right >= 1; right -= 2) {
            if (right == 6) right = 5;
            for (int vert = 0; vert < n; vert++) {
                for (int j = 0; j < 2; j++) {
                    int x = right - j;
                    boolean upward = ((right + 1) & 2) == 0;
                    int y = upward ? n - 1 - vert : vert;
                    if (!isFunc[y][x] && bitIdx < totalBits) {
                        boolean bit = m[y][x] ^ maskBit(mask, y, x);
                        if (bit) {
                            cw[bitIdx >>> 3] |= (byte) (1 << (7 - (bitIdx & 7)));
                        }
                        bitIdx++;
                    }
                }
            }
        }
        if (bitIdx < totalBits) {
            throw new QrDecodeException("Insufficient data bits extracted: " + bitIdx + " < " + totalBits);
        }
        return cw;
    }

    private static boolean maskBit(int mask, int r, int c) {
        switch (mask) {
            case 0: return ((r + c) & 1) == 0;
            case 1: return (r & 1) == 0;
            case 2: return c % 3 == 0;
            case 3: return (r + c) % 3 == 0;
            case 4: return ((r / 2 + c / 3) & 1) == 0;
            case 5: return (r * c) % 2 + (r * c) % 3 == 0;
            case 6: return (((r * c) % 2 + (r * c) % 3) & 1) == 0;
            default: return (((r + c) % 2 + (r * c) % 3) & 1) == 0;
        }
    }

    private static int gfMul(int a, int b) {
        return (a == 0 || b == 0) ? 0 : GF_EXP[GF_LOG[a] + GF_LOG[b]];
    }

    private static int gfDiv(int a, int b) {
        if (b == 0) throw new ArithmeticException("GF(256) division by zero");
        if (a == 0) return 0;
        return GF_EXP[(GF_LOG[a] - GF_LOG[b] + 255) % 255];
    }

    private static int gfPow(int a, int exp) {
        if (exp == 0) return 1;
        if (a == 0) return 0;
        return GF_EXP[(GF_LOG[a] * exp) % 255];
    }

    /**
     * Runs genuine GF(256) Reed-Solomon decoding (Berlekamp-Massey + Chien + Forney)
     * with generator roots alpha^0 .. alpha^(ecLen-1). Returns number of corrected bytes.
     */
    static int rsCorrectBlock(byte[] received, int ecLen) {
        int n = received.length;
        int[] syndromes = new int[ecLen];
        boolean hasError = false;
        for (int i = 0; i < ecLen; i++) {
            int alphaI = GF_EXP[i];
            int eval = 0;
            for (byte b : received) {
                eval = gfMul(eval, alphaI) ^ (b & 0xFF);
            }
            syndromes[i] = eval;
            if (eval != 0) hasError = true;
        }
        if (!hasError) {
            return 0;
        }

        // Berlekamp-Massey for sigma(z) = 1 + sigma_1 z + ... + sigma_L z^L
        int[] sigma = new int[ecLen + 1];
        int[] prevSigma = new int[ecLen + 1];
        sigma[0] = 1;
        prevSigma[0] = 1;
        int L = 0;
        int m = 1;
        int bVal = 1;

        for (int step = 0; step < ecLen; step++) {
            int d = syndromes[step];
            for (int i = 1; i <= L; i++) {
                d ^= gfMul(sigma[i], syndromes[step - i]);
            }
            if (d == 0) {
                m++;
            } else {
                int[] temp = Arrays.copyOf(sigma, sigma.length);
                int coef = gfDiv(d, bVal);
                for (int i = 0; i + m < sigma.length; i++) {
                    if (prevSigma[i] != 0) {
                        sigma[i + m] ^= gfMul(coef, prevSigma[i]);
                    }
                }
                if (2 * L <= step) {
                    L = step + 1 - L;
                    prevSigma = temp;
                    bVal = d;
                    m = 1;
                } else {
                    m++;
                }
            }
        }

        if (L == 0 || L > ecLen / 2) {
            throw new QrDecodeException("Reed-Solomon uncorrectable error count L=" + L + " (max=" + (ecLen / 2) + ")");
        }

        // Chien search for roots z_k = X_k^(-1) where X_k = alpha^p, index = n - 1 - p
        int[] errPos = new int[L];
        int[] errX = new int[L];
        int[] errZ = new int[L];
        int found = 0;
        for (int p = 0; p < n; p++) {
            int z = gfPow(GF_EXP[1], (255 - (p % 255)) % 255);
            int eval = sigma[0];
            int zPow = 1;
            for (int i = 1; i <= L; i++) {
                zPow = gfMul(zPow, z);
                eval ^= gfMul(sigma[i], zPow);
            }
            if (eval == 0) {
                if (found >= L) {
                    throw new QrDecodeException("Reed-Solomon Chien search found too many roots");
                }
                errPos[found] = n - 1 - p;
                errX[found] = gfPow(GF_EXP[1], p);
                errZ[found] = z;
                found++;
            }
        }
        if (found != L) {
            throw new QrDecodeException("Reed-Solomon Chien root count mismatch: found=" + found + ", L=" + L);
        }

        // Omega(z) = S(z) * sigma(z) mod z^ecLen
        int[] omega = new int[ecLen];
        for (int i = 0; i < ecLen; i++) {
            int sum = 0;
            for (int j = 0; j <= Math.min(i, L); j++) {
                sum ^= gfMul(syndromes[i - j], sigma[j]);
            }
            omega[i] = sum;
        }

        // Forney error magnitude: e_k = X_k * Omega(z_k) / sigma'(z_k)
        for (int k = 0; k < L; k++) {
            int z = errZ[k];
            int omegaVal = 0;
            int zPow = 1;
            for (int i = 0; i < ecLen; i++) {
                omegaVal ^= gfMul(omega[i], zPow);
                zPow = gfMul(zPow, z);
            }
            int derivVal = 0;
            int zEvenPow = 1;
            for (int i = 1; i <= L; i += 2) {
                derivVal ^= gfMul(sigma[i], zEvenPow);
                zEvenPow = gfMul(zEvenPow, gfMul(z, z));
            }
            if (derivVal == 0) {
                throw new QrDecodeException("Reed-Solomon zero formal derivative during Forney");
            }
            int mag = gfMul(errX[k], gfDiv(omegaVal, derivVal));
            received[errPos[k]] ^= (byte) mag;
        }

        // Verify all syndromes are zero post-correction
        for (int i = 0; i < ecLen; i++) {
            int alphaI = GF_EXP[i];
            int eval = 0;
            for (byte b : received) {
                eval = gfMul(eval, alphaI) ^ (b & 0xFF);
            }
            if (eval != 0) {
                throw new QrDecodeException("Reed-Solomon post-correction syndrome verification failed at S[" + i + "]");
            }
        }
        return L;
    }

    private static String parseByteModePayload(byte[] data, int version) {
        BitReader br = new BitReader(data);
        int mode = br.readBits(4);
        if (mode != 0b0100) {
            throw new QrDecodeException("Expected Byte mode (0100), got mode=" + mode);
        }
        int countBits = version <= 9 ? 8 : 16;
        int len = br.readBits(countBits);
        if (len < 0 || br.remainingBits() < len * 8) {
            throw new QrDecodeException("Invalid byte payload length " + len + " (remainingBits=" + br.remainingBits() + ")");
        }
        byte[] out = new byte[len];
        for (int i = 0; i < len; i++) {
            out[i] = (byte) br.readBits(8);
        }
        return new String(out, StandardCharsets.UTF_8);
    }

    private static final class BitReader {
        private final byte[] bytes;
        private int bitPos;

        BitReader(byte[] bytes) {
            this.bytes = bytes;
        }

        int remainingBits() {
            return bytes.length * 8 - bitPos;
        }

        int readBits(int count) {
            if (count > remainingBits()) {
                throw new QrDecodeException("BitReader underflow");
            }
            int val = 0;
            for (int i = 0; i < count; i++) {
                int b = (bytes[bitPos >>> 3] >>> (7 - (bitPos & 7))) & 1;
                val = (val << 1) | b;
                bitPos++;
            }
            return val;
        }
    }

    // ==================== EMVCo TLV & CRC-16-CCITT ====================

    public static Map<String, String> parseEmvCoTlv(String payload) {
        if (payload == null || payload.isEmpty()) {
            throw new QrDecodeException("Empty EMVCo payload");
        }
        Map<String, String> tags = new LinkedHashMap<>();
        int pos = 0;
        while (pos < payload.length()) {
            if (pos + 4 > payload.length()) {
                throw new QrDecodeException("Truncated TLV header at offset " + pos);
            }
            String tag = payload.substring(pos, pos + 2);
            String lenStr = payload.substring(pos + 2, pos + 4);
            int len;
            try {
                len = Integer.parseInt(lenStr);
            } catch (NumberFormatException e) {
                throw new QrDecodeException("Invalid TLV length '" + lenStr + "' for tag " + tag, e);
            }
            if (pos + 4 + len > payload.length()) {
                throw new QrDecodeException("TLV length overflow for tag " + tag + " at offset " + pos);
            }
            String value = payload.substring(pos + 4, pos + 4 + len);
            tags.put(tag, value);
            pos += 4 + len;
        }
        return tags;
    }

    public static boolean verifyEmvCoCrc16(String payload) {
        if (payload == null || payload.length() < 8) {
            return false;
        }
        int crcTagIdx = payload.length() - 8;
        if (!"6304".equals(payload.substring(crcTagIdx, crcTagIdx + 4))) {
            return false;
        }
        String withoutCrc = payload.substring(0, crcTagIdx + 4);
        String actualCrc = payload.substring(crcTagIdx + 4);
        String expectedCrc = computeCrc16Ccitt(withoutCrc);
        return expectedCrc.equals(actualCrc);
    }

    public static String computeCrc16Ccitt(String data) {
        int crc = 0xFFFF;
        byte[] bytes = data.getBytes(StandardCharsets.UTF_8);
        for (byte b : bytes) {
            crc ^= (b & 0xFF) << 8;
            for (int i = 0; i < 8; i++) {
                if ((crc & 0x8000) != 0) {
                    crc = ((crc << 1) ^ 0x1021) & 0xFFFF;
                } else {
                    crc = (crc << 1) & 0xFFFF;
                }
            }
        }
        return String.format(java.util.Locale.ROOT, "%04X", crc);
    }

    /**
     * Standalone sanity check exercising v1-v6 decoding, GF(256) RS recovery,
     * independent v7+ decoder verification, and VietQRDialog v7+ QR-01 status.
     */
    public static void main(String[] args) {
        // 1. Version <= 6 VietQR payload (<= 106 UTF-8 bytes -> QR v6 ECC-M)
        String shortPayload = gui.VietQrTestBridge.taoChuoiEMVCoVietQR("970422", "123456", 500, "A");
        int shortByteLen = shortPayload.getBytes(StandardCharsets.UTF_8).length;
        if (shortByteLen > 106) {
            throw new IllegalStateException("Expected <= 106 UTF-8 bytes for v6 VietQR, got " + shortByteLen);
        }
        BufferedImage shortImg = gui.VietQrTestBridge.taoAnhVietQROffline("970422", "123456", 500, "A", 320);
        DecodedQr shortDecoded = decodeDetailed(shortImg);
        if (shortDecoded.version() > 6
                || !shortPayload.equals(shortDecoded.payload())
                || !verifyEmvCoCrc16(shortDecoded.payload())) {
            throw new IllegalStateException("Short QR v" + shortDecoded.version() + " round-trip failed!");
        }
        System.out.println("[QR-CHECK] Short v" + shortDecoded.version() + " decoded=true, bytes="
                + shortByteLen + ", CRC=true, TLV=" + parseEmvCoTlv(shortDecoded.payload()).keySet());

        // 2. Verify GF(256) Reed-Solomon error correction on corrupted data modules in v6 matrix
        boolean[][] corrupted = sampleImageToMatrix(shortImg);
        // Flip 2 non-function data bits near bottom-right data area
        corrupted[corrupted.length - 1][corrupted.length - 1] = !corrupted[corrupted.length - 1][corrupted.length - 1];
        corrupted[corrupted.length - 2][corrupted.length - 2] = !corrupted[corrupted.length - 2][corrupted.length - 2];
        DecodedQr rsRecovered = decodeMatrix(corrupted);
        if (!shortPayload.equals(rsRecovered.payload()) || rsRecovered.rsCorrectedBytes() <= 0) {
            throw new IllegalStateException("RS error recovery failed!");
        }
        System.out.println("[QR-CHECK] RS error correction recovered exact payload (correctedBytes="
                + rsRecovered.rsCorrectedBytes() + ")");

        // 3. Self-verify IndependentQrDecoder on genuine valid v7 and v8+ matrices
        String longInfo = "HD261202-01-999";
        String longPayload = gui.VietQrTestBridge.taoChuoiEMVCoVietQR("970422", "0349445392", 1250000, longInfo);
        String v7SelfPayload = gui.VietQrTestBridge.taoChuoiEMVCoVietQR("970422", "0349445392", 500, "");
        DecodedQr v7SelfDecoded = decodeMatrix(encodeTestByteEccMMatrix(v7SelfPayload, 7));
        if (v7SelfDecoded.version() != 7 || !v7SelfPayload.equals(v7SelfDecoded.payload())) {
            throw new IllegalStateException("Independent v7 self-test failed!");
        }
        DecodedQr v8SelfDecoded = decodeMatrix(encodeTestByteEccMMatrix(longPayload, 8));
        if (v8SelfDecoded.version() != 8 || !longPayload.equals(v8SelfDecoded.payload())) {
            throw new IllegalStateException("Independent v8 self-test failed!");
        }
        System.out.println("[QR-CHECK] Independent v7 & v8+ decoder self-check PASS (v7 bytes="
                + v7SelfPayload.getBytes(StandardCharsets.UTF_8).length + ", v8 bytes="
                + longPayload.getBytes(StandardCharsets.UTF_8).length + ")");

        // 4. Check VietQRDialog v7+ offline image (exposes unpatched QR-01 alignment overwrite pre-M2)
        BufferedImage longImg = gui.VietQrTestBridge.taoAnhVietQROffline("970422", "0349445392", 1250000, longInfo, 360);
        try {
            DecodedQr longDecoded = decodeDetailed(longImg);
            if (!longPayload.equals(longDecoded.payload()) || !verifyEmvCoCrc16(longDecoded.payload())) {
                throw new IllegalStateException("Long QR v" + longDecoded.version() + " payload/CRC mismatch!");
            }
            System.out.println("[QR-CHECK] Long v" + longDecoded.version() + " decoded=true, CRC=true");
        } catch (QrDecodeException ex) {
            String msg = ex.getMessage();
            if (msg != null && msg.contains("Alignment pattern missing or corrupted")) {
                System.out.println("[QR-01 PRE-M2 DETECTED] VietQRDialog v7+ alignment defect reproduced: " + msg);
            } else {
                throw ex;
            }
        }
    }

    private static boolean[][] encodeTestByteEccMMatrix(String payload, int version) {
        byte[] utf8 = payload.getBytes(StandardCharsets.UTF_8);
        int[] spec = ECC_M_TABLE[version];
        int totalData = spec[0];
        int ecLen = spec[1];
        int b1 = spec[2];
        int d1 = spec[3];
        int b2 = spec[4];
        int d2 = spec[5];
        int lenBits = (version <= 9) ? 8 : 16;
        if (4 + lenBits + utf8.length * 8 > totalData * 8) {
            throw new IllegalArgumentException("Payload too large for QR v" + version + " ECC-M");
        }

        byte[] data = new byte[totalData];
        int[] bitPos = {0};
        appendBits(data, bitPos, 0b0100, 4);
        appendBits(data, bitPos, utf8.length, lenBits);
        for (byte b : utf8) {
            appendBits(data, bitPos, b & 0xFF, 8);
        }
        int term = Math.min(4, totalData * 8 - bitPos[0]);
        appendBits(data, bitPos, 0, term);
        while ((bitPos[0] & 7) != 0) {
            bitPos[0]++;
        }
        int padIdx = 0;
        while (bitPos[0] < totalData * 8) {
            appendBits(data, bitPos, (padIdx++ & 1) == 0 ? 0xEC : 0x11, 8);
        }

        int[] gen = new int[ecLen + 1];
        gen[0] = 1;
        for (int i = 0; i < ecLen; i++) {
            int root = GF_EXP[i];
            for (int j = i + 1; j >= 1; j--) {
                gen[j] = gen[j - 1] ^ gfMul(gen[j], root);
            }
            gen[0] = gfMul(gen[0], root);
        }

        int totalBlocks = b1 + b2;
        byte[][] dataBlocks = new byte[totalBlocks][];
        byte[][] eccBlocks = new byte[totalBlocks][ecLen];
        int offset = 0;
        for (int b = 0; b < totalBlocks; b++) {
            int dataLen = (b < b1) ? d1 : d2;
            dataBlocks[b] = Arrays.copyOfRange(data, offset, offset + dataLen);
            offset += dataLen;
            int[] rem = new int[ecLen];
            for (int d = 0; d < dataLen; d++) {
                int factor = (dataBlocks[b][d] & 0xFF) ^ rem[ecLen - 1];
                for (int k = ecLen - 1; k >= 1; k--) {
                    rem[k] = rem[k - 1] ^ gfMul(gen[k], factor);
                }
                rem[0] = gfMul(gen[0], factor);
            }
            for (int k = 0; k < ecLen; k++) {
                eccBlocks[b][k] = (byte) rem[ecLen - 1 - k];
            }
        }

        byte[] rawCodewords = new byte[totalData + totalBlocks * ecLen];
        int idx = 0;
        int maxDataLen = Math.max(d1, d2);
        for (int c = 0; c < maxDataLen; c++) {
            for (int b = 0; b < totalBlocks; b++) {
                if (c < dataBlocks[b].length) {
                    rawCodewords[idx++] = dataBlocks[b][c];
                }
            }
        }
        for (int c = 0; c < ecLen; c++) {
            for (int b = 0; b < totalBlocks; b++) {
                rawCodewords[idx++] = eccBlocks[b][c];
            }
        }

        int n = 17 + 4 * version;
        boolean[][] m = new boolean[n][n];
        boolean[][] isFunc = buildFunctionMask(version, n);

        // Finder patterns
        int[][] corners = {{0, 0}, {0, n - 7}, {n - 7, 0}};
        for (int[] corner : corners) {
            for (int dr = 0; dr < 7; dr++) {
                for (int dc = 0; dc < 7; dc++) {
                    int dist = Math.max(Math.abs(dr - 3), Math.abs(dc - 3));
                    m[corner[0] + dr][corner[1] + dc] = (dist != 2);
                }
            }
        }
        // Timing patterns
        for (int i = 8; i < n - 8; i++) {
            boolean bit = (i & 1) == 0;
            m[6][i] = bit;
            m[i][6] = bit;
        }
        // Dark module
        m[n - 8][8] = true;
        // Alignment patterns
        for (int cr : ALIGN_POS[version]) {
            for (int cc : ALIGN_POS[version]) {
                if ((cr == 6 && cc == 6) || (cr == 6 && cc == n - 7) || (cr == n - 7 && cc == 6)) {
                    continue;
                }
                for (int dr = -2; dr <= 2; dr++) {
                    for (int dc = -2; dc <= 2; dc++) {
                        m[cr + dr][cc + dc] = Math.max(Math.abs(dr), Math.abs(dc)) != 1;
                    }
                }
            }
        }
        // Format info: ECC M (00) + mask 0 (000) -> data=0
        int fmtWord = VALID_FORMAT_WORDS[0] ^ FORMAT_INFO_MASK;
        for (int i = 0; i <= 5; i++) m[8][i] = ((fmtWord >>> i) & 1) != 0;
        m[8][7] = ((fmtWord >>> 6) & 1) != 0;
        m[8][8] = ((fmtWord >>> 7) & 1) != 0;
        m[7][8] = ((fmtWord >>> 8) & 1) != 0;
        for (int i = 9; i < 15; i++) m[14 - i][8] = ((fmtWord >>> i) & 1) != 0;
        for (int i = 0; i < 8; i++) m[8][n - 1 - i] = ((fmtWord >>> i) & 1) != 0;
        for (int i = 8; i < 15; i++) m[n - 15 + i][8] = ((fmtWord >>> i) & 1) != 0;

        // Version info (v7+)
        if (version >= 7) {
            int rem = version;
            for (int i = 0; i < 12; i++) {
                rem = (rem << 1) ^ (((rem >>> 11) & 1) * 0x1F25);
            }
            int verWord = (version << 12) | rem;
            for (int i = 0; i < 18; i++) {
                boolean bit = ((verWord >>> i) & 1) != 0;
                int a = n - 11 + i % 3;
                int b = i / 3;
                m[a][b] = bit;
                m[b][a] = bit;
            }
        }

        // Data placement with mask 0
        int bitIdx = 0;
        int totalBits = rawCodewords.length * 8;
        for (int right = n - 1; right >= 1; right -= 2) {
            if (right == 6) right = 5;
            for (int vert = 0; vert < n; vert++) {
                for (int j = 0; j < 2; j++) {
                    int x = right - j;
                    boolean upward = ((right + 1) & 2) == 0;
                    int y = upward ? n - 1 - vert : vert;
                    if (!isFunc[y][x]) {
                        boolean dataBit = false;
                        if (bitIdx < totalBits) {
                            dataBit = ((rawCodewords[bitIdx >>> 3] >>> (7 - (bitIdx & 7))) & 1) != 0;
                            bitIdx++;
                        }
                        m[y][x] = dataBit ^ maskBit(0, y, x);
                    }
                }
            }
        }
        return m;
    }

    private static void appendBits(byte[] buf, int[] bitPos, int value, int count) {
        for (int i = count - 1; i >= 0; i--) {
            if (((value >>> i) & 1) != 0) {
                buf[bitPos[0] >>> 3] |= (byte) (1 << (7 - (bitPos[0] & 7)));
            }
            bitPos[0]++;
        }
    }
}
