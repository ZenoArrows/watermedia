package org.watermedia.api.render;
import com.sun.jna.*;
import java.util.*;

// JNA binding for your native texture compression library
public interface ISPCTextureCompressor extends Library {
    // Load the native library (replace "yourlib" with actual base name)
    ISPCTextureCompressor INSTANCE = Native.loadLibrary("ispc_texcomp", ISPCTextureCompressor.class);

    // ----------------------------
    // Structures
    // ----------------------------

    public static class RgbaSurface extends Structure {
        public Pointer ptr;   // uint8_t*
        public int width;
        public int height;
        public int stride;    // in bytes

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList("ptr", "width", "height", "stride");
        }
    }

    public static class Bc7EncSettings extends Structure {
        public byte[] mode_selection = new byte[4]; // bool[4]
        public int[] refineIterations = new int[8]; // int[8]

        public byte skip_mode2; // bool
        public int fastSkipTreshold_mode1;
        public int fastSkipTreshold_mode3;
        public int fastSkipTreshold_mode7;

        public int mode45_channel0;
        public int refineIterations_channel;

        public int channels;

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList(
                    "mode_selection",
                    "refineIterations",
                    "skip_mode2",
                    "fastSkipTreshold_mode1",
                    "fastSkipTreshold_mode3",
                    "fastSkipTreshold_mode7",
                    "mode45_channel0",
                    "refineIterations_channel",
                    "channels"
            );
        }
    }

    public static class Bc6hEncSettings extends Structure {
        public byte slow_mode; // bool
        public byte fast_mode; // bool
        public int refineIterations_1p;
        public int refineIterations_2p;
        public int fastSkipTreshold;

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList(
                    "slow_mode", "fast_mode",
                    "refineIterations_1p", "refineIterations_2p",
                    "fastSkipTreshold"
            );
        }
    }

    public static class EtcEncSettings extends Structure {
        public int fastSkipTreshold;

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList("fastSkipTreshold");
        }
    }

    public static class AstcEncSettings extends Structure {
        public int block_width;
        public int block_height;
        public int channels;

        public int fastSkipTreshold;
        public int refineIterations;

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList(
                    "block_width", "block_height", "channels",
                    "fastSkipTreshold", "refineIterations"
            );
        }
    }

    // profiles for RGB data (alpha channel will be ignored)
    void GetProfile_ultrafast(Bc7EncSettings settings);
    void GetProfile_veryfast(Bc7EncSettings settings);
    void GetProfile_fast(Bc7EncSettings settings);
    void GetProfile_basic(Bc7EncSettings settings);
    void GetProfile_slow(Bc7EncSettings settings);

    // profiles for RGBA inputs
    void GetProfile_alpha_ultrafast(Bc7EncSettings settings);
    void GetProfile_alpha_veryfast(Bc7EncSettings settings);
    void GetProfile_alpha_fast(Bc7EncSettings settings);
    void GetProfile_alpha_basic(Bc7EncSettings settings);
    void GetProfile_alpha_slow(Bc7EncSettings settings);

    // profiles for BC6H (RGB HDR)
    void GetProfile_bc6h_veryfast(Bc6hEncSettings settings);
    void GetProfile_bc6h_fast(Bc6hEncSettings settings);
    void GetProfile_bc6h_basic(Bc6hEncSettings settings);
    void GetProfile_bc6h_slow(Bc6hEncSettings settings);
    void GetProfile_bc6h_veryslow(Bc6hEncSettings settings);

    // profiles for ETC
    void GetProfile_etc_slow(EtcEncSettings settings);

    // profiles for ASTC
    void GetProfile_astc_fast(AstcEncSettings settings, int block_width, int block_height);
    void GetProfile_astc_alpha_fast(AstcEncSettings settings, int block_width, int block_height);
    void GetProfile_astc_alpha_slow(AstcEncSettings settings, int block_width, int block_height);

    // helper function to replicate border pixels for the desired block sizes (bpp = 32 or 64)
    void ReplicateBorders(RgbaSurface dst_slice, RgbaSurface src_tex, int x, int y, int bpp);

    /*
    Notes:
        - input width and height need to be a multiple of block size
        - LDR input is 32 bit/pixel (sRGB), HDR is 64 bit/pixel (half float)
            - for BC4 input is 8bit/pixel (R8), for BC5 input is 16bit/pixel (RG8)
        - dst buffer must be allocated with enough space for the compressed texture:
            - 8 bytes/block for BC1/BC4/ETC1,
            - 16 bytes/block for BC3/BC5/BC6H/BC7/ASTC
        - the blocks are stored in raster scan order (natural CPU texture layout)
        - use the GetProfile_* functions to select various speed/quality tradeoffs
        - the RGB profiles are slightly faster as they ignore the alpha channel
    */
    void CompressBlocksBC1(RgbaSurface src, Pointer dst);
    void CompressBlocksBC3(RgbaSurface src, Pointer dst);
    void CompressBlocksBC4(RgbaSurface src, Pointer dst);
    void CompressBlocksBC5(RgbaSurface src, Pointer dst);
    void CompressBlocksBC6H(RgbaSurface src, Pointer dst, Bc6hEncSettings settings);
    void CompressBlocksBC7(RgbaSurface src, Pointer dst, Bc7EncSettings settings);
    void CompressBlocksETC1(RgbaSurface src, Pointer dst, EtcEncSettings settings);
    void CompressBlocksASTC(RgbaSurface src, Pointer dst, AstcEncSettings settings);
}
