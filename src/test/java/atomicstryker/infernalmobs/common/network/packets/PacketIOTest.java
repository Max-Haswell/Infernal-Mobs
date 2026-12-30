package atomicstryker.infernalmobs.common.network.packets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

import org.junit.jupiter.api.Test;

class PacketIOTest {

    @Test
    void stringRoundTrip() {
        ByteBuf buffer = Unpooled.buffer();
        PacketIO.writeString(buffer, "Zombie");

        assertEquals("Zombie", PacketIO.readString(buffer));
    }

    @Test
    void emptyStringRoundTrip() {
        ByteBuf buffer = Unpooled.buffer();
        PacketIO.writeString(buffer, "");

        assertEquals("", PacketIO.readString(buffer));
    }

    @Test
    void rejectsNegativeLength() {
        ByteBuf buffer = Unpooled.buffer();
        buffer.writeShort(-1);

        assertThrows(IllegalArgumentException.class, () -> PacketIO.readString(buffer));
    }

    @Test
    void rejectsLengthBeyondReadableBytes() {
        ByteBuf buffer = Unpooled.buffer();
        buffer.writeShort(500);

        assertThrows(IllegalArgumentException.class, () -> PacketIO.readString(buffer));
    }

    @Test
    void rejectsOversizedLength() {
        ByteBuf buffer = Unpooled.buffer();
        buffer.writeShort(PacketIO.MAX_STRING_LENGTH + 1);
        for (int i = 0; i < PacketIO.MAX_STRING_LENGTH + 1; i++) buffer.writeChar('a');

        assertThrows(IllegalArgumentException.class, () -> PacketIO.readString(buffer));
    }

    @Test
    void writeRejectsOversizedString() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < PacketIO.MAX_STRING_LENGTH + 1; i++) builder.append('a');
        ByteBuf buffer = Unpooled.buffer();

        assertThrows(
            IllegalArgumentException.class,
            () -> PacketIO.writeString(buffer, builder.toString()));
    }
}
