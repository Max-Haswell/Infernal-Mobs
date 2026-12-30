package atomicstryker.infernalmobs.common.network.packets;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.modifiers.MobModifier;
import atomicstryker.infernalmobs.common.network.NetworkHelper.IPacket;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

public class MobModsPacket implements IPacket {

    /**
     * See the note on the same constant in {@link HealthPacket}: server-side answers are limited to entities in the
     * named player's world and near them.
     */
    private static final double MAX_REQUEST_DISTANCE_SQ = 256D * 256D;

    private String stringData;
    private int entID;
    private byte sentFromServer;

    public MobModsPacket() {}

    public MobModsPacket(String str, int i, byte ir) {
        stringData = str;
        entID = i;
        sentFromServer = ir;
    }

    @Override
    public void writeBytes(ChannelHandlerContext ctx, ByteBuf bytes) {
        bytes.writeByte(sentFromServer);
        PacketIO.writeString(bytes, stringData);
        bytes.writeInt(entID);
    }

    @Override
    public void readBytes(ChannelHandlerContext ctx, ByteBuf bytes) {
        sentFromServer = bytes.readByte();
        try {
            stringData = PacketIO.readString(bytes);
        } catch (IllegalArgumentException e) {
            return;
        }
        entID = bytes.readInt();

        if (sentFromServer != 0) {
            // so we are on client now
            InfernalMobsCore.proxy.onMobModsPacketToClient(stringData, entID);
        } else {
            // else we are on serverside
            EntityPlayerMP p = MinecraftServer.getServer()
                .getConfigurationManager()
                .func_152612_a(stringData);
            if (p != null) {
                Entity ent = p.worldObj.getEntityByID(entID);
                if (ent instanceof EntityLivingBase && ent.worldObj == p.worldObj
                    && ent.getDistanceSqToEntity(p) <= MAX_REQUEST_DISTANCE_SQ) {
                    EntityLivingBase e = (EntityLivingBase) ent;
                    MobModifier mod = InfernalMobsCore.getMobModifiers(e);
                    if (mod != null) {
                        stringData = mod.getLinkedModNameUntranslated();
                        InfernalMobsCore.instance().networkHelper
                            .sendPacketToPlayer(new MobModsPacket(stringData, entID, (byte) 1), p);
                        InfernalMobsCore.instance()
                            .sendHealthPacket(e, mod.getActualHealth(e));
                    }
                }
            }
        }
    }

}
