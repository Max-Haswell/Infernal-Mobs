package atomicstryker.infernalmobs.common.network.packets;

import io.netty.buffer.ByteBuf;

/**
 * Length-prefixed UTF-16 string encoding shared by the string-carrying packets. The length is written by trusted
 * (own) code but read from the wire, so it is validated before allocating: a forged negative or huge length from a
 * malicious client must not cause a crash or a giant allocation in the Netty decode thread.
 */
final class PacketIO {

    static final int MAX_STRING_LENGTH = 1024;

    private PacketIO() {}

    static void writeString(ByteBuf bytes, String value) {
        String string = value == null ? "" : value;
        if (string.length() > MAX_STRING_LENGTH) {
            throw new IllegalArgumentException(
                "String to write is longer than the supported maximum of " + MAX_STRING_LENGTH + " characters");
        }
        bytes.writeShort(string.length());
        for (char c : string.toCharArray()) bytes.writeChar(c);
    }

    static String readString(ByteBuf bytes) {
        if (bytes.readableBytes() < 2) {
            throw new IllegalArgumentException("Packet truncated before string length");
        }
        short len = bytes.readShort();
        if (!isValidStringLength(len, bytes.readableBytes())) {
            throw new IllegalArgumentException("Invalid string length in packet: " + len);
        }
        char[] chars = new char[len];
        for (int i = 0; i < len; i++) chars[i] = bytes.readChar();
        return String.valueOf(chars);
    }

    static boolean isValidStringLength(int len, int readableBytes) {
        return len >= 0 && len <= MAX_STRING_LENGTH && len <= readableBytes / 2;
    }
}
