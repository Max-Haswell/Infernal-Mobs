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

public class HealthPacket implements IPacket {

    /**
     * Server-side requests name the asking player in the payload, which a modified client could spoof. The reply only
     * ever goes to the named player, so the remaining impact of spoofing is unwanted replies. Limiting answers to
     * entities in the named player's world and near them keeps that impact down to data the player's own client would
     * legitimately request anyway.
     */
    private static final double MAX_REQUEST_DISTANCE_SQ = 256D * 256D;

    private String stringData;
    private int entID;
    private float health;
    private float maxhealth;

    public HealthPacket() {}

    public HealthPacket(String u, int i, float f1, float f2) {
        stringData = u;
        entID = i;
        health = f1;
        maxhealth = f2;
    }

    @Override
    public void writeBytes(ChannelHandlerContext ctx, ByteBuf bytes) {
        PacketIO.writeString(bytes, stringData);
        bytes.writeInt(entID);
        bytes.writeFloat(health);
        bytes.writeFloat(maxhealth);
    }

    @Override
    public void readBytes(ChannelHandlerContext ctx, ByteBuf bytes) {
        try {
            stringData = PacketIO.readString(bytes);
        } catch (IllegalArgumentException e) {
            return;
        }
        entID = bytes.readInt();
        health = bytes.readFloat();
        maxhealth = bytes.readFloat();

        // client always sends packets with health = maxhealth = 0
        if (maxhealth > 0) {
            InfernalMobsCore.proxy.onHealthPacketForClient(stringData, entID, health, maxhealth);
        } else {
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
                        health = mod.getActualHealth(e);
                        maxhealth = mod.getActualMaxHealth(e);
                        InfernalMobsCore.instance().networkHelper
                            .sendPacketToPlayer(new HealthPacket(stringData, entID, health, maxhealth), p);
                    }
                }
            }
        }
    }

}
