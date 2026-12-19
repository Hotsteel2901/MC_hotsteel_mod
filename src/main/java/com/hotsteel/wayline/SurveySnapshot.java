package com.hotsteel.wayline;

import com.hotsteel.HotSteel;
import com.hotsteel.frontier.*;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;

/** One snapshot to its owner, no C2S messages, chunk loads, undiscovered coordinates or shared storage. */
public record SurveySnapshot(List<Pin> pins, BlockPos current, float yaw, int progress) implements CustomPacketPayload {
    public static final int MAX=18;
    public record Pin(int kind,BlockPos at){}
    public static final Type<SurveySnapshot> TYPE=new Type<>(HotSteel.id("wayline_map"));
    public static final StreamCodec<RegistryFriendlyByteBuf,SurveySnapshot> CODEC=new StreamCodec<>() {
        public SurveySnapshot decode(RegistryFriendlyByteBuf b) {
            int n=b.readVarInt();
            if(n<0||n>MAX) throw new io.netty.handler.codec.DecoderException("invalid survey pin count");
            var pins=new ArrayList<Pin>(n);
            for(int j=0;j<n;j++) {
                int kind=b.readUnsignedByte();
                if(kind>17) throw new io.netty.handler.codec.DecoderException("invalid survey pin type");
                pins.add(new Pin(kind,b.readBlockPos()));
            }
            var current=b.readBoolean()?b.readBlockPos():null;
            return new SurveySnapshot(List.copyOf(pins),current,b.readFloat(),b.readUnsignedByte());
        }
        public void encode(RegistryFriendlyByteBuf b,SurveySnapshot map) {
            b.writeVarInt(map.pins.size());
            for(var p:map.pins){b.writeByte(p.kind);b.writeBlockPos(p.at);}
            b.writeBoolean(map.current!=null);
            if(map.current!=null)b.writeBlockPos(map.current);
            b.writeFloat(map.yaw);b.writeByte(map.progress);
        }
    };
    @Override public Type<SurveySnapshot> type(){return TYPE;}
    public static void init(){PayloadTypeRegistry.playS2C().register(TYPE,CODEC);}
    public static List<Pin> pins(CompoundTag data) {
        var pins=new ArrayList<Pin>(MAX);
        for(var r:ReachRoute.values()) {
            pin(pins,data,ReachFieldSurvey.regionKey(r),r.ordinal());
            pin(pins,data,"FieldKnown_"+r.id,5+r.ordinal());
        }
        pin(pins,data,"ArchiveSite",10);
        pin(pins,data,"KilnSite",11);
        pin(pins,data,"WaylineSite",12);
        pin(pins,data,"ArchiveHome",13);
        pin(pins,data,"KilnHome",14);
        pin(pins,data,"WaylineReedSample",15);
        pin(pins,data,"WaylineIronSample",16);
        pin(pins,data,"BellSite",17);
        return List.copyOf(pins);
    }
    private static void pin(List<Pin> pins,CompoundTag d,String key,int id){
        if(d.contains(key,net.minecraft.nbt.Tag.TAG_LONG)) pins.add(new Pin(id,BlockPos.of(d.getLong(key))));
    }
    public static boolean open(ServerPlayer p) {
        if(!ServerPlayNetworking.canSend(p,TYPE))return false;
        var level=p.serverLevel();
        boolean inside=ReachTravel.inReach(level);
        if(inside) {
            var route=ReachRoute.at(level,p.blockPosition());
            if(route!=null) ReachFieldSurvey.sight(p,route,p.blockPosition());
        }
        var data=ReachState.progress(p);
        ServerPlayNetworking.send(p,new SurveySnapshot(pins(data),inside?p.blockPosition():null,p.getYRot(),Wayline.progress(data)));
        return true;
    }
}
