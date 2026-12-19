package com.hotsteel.archive;

import com.hotsteel.HotSteel;
import com.hotsteel.frontier.ReachFieldSurvey;
import com.hotsteel.frontier.ReachRoute;
import com.hotsteel.frontier.ReachState;
import com.hotsteel.frontier.ReachTravel;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import java.util.ArrayList;
import java.util.List;

/** One bounded, private, one-way snapshot. Nothing is stored on the physical chart. */
public record ArchiveChartPayload(ItemStack book) implements CustomPacketPayload {
    public static final Type<ArchiveChartPayload> TYPE=new Type<>(HotSteel.id("archive_chart"));
    public static final StreamCodec<RegistryFriendlyByteBuf,ArchiveChartPayload> STREAM=StreamCodec.composite(
        ItemStack.STREAM_CODEC,ArchiveChartPayload::book,ArchiveChartPayload::new);
    public static void init() { PayloadTypeRegistry.playS2C().register(TYPE,STREAM); }
    @Override public Type<ArchiveChartPayload> type() { return TYPE; }
    static void open(ServerPlayer p) {
        if (!ServerPlayNetworking.canSend(p,TYPE)) { ArchiveJournal.say(p,"client_required");return; }
        if (ReachTravel.inReach(p.serverLevel())) {
            var r=ReachRoute.at(p.serverLevel(),p.blockPosition());
            if (r!=null) ReachFieldSurvey.sight(p,r,p.blockPosition());
        }
        var data=ReachState.progress(p);
        var pages=new ArrayList<Filterable<Component>>();
        pages.add(page(Component.translatable("archive.hotsteel.chart_cover")));
        var regions=Component.translatable("archive.hotsteel.chart_regions");
        int unknown=0, written=0;
        for(var r:ReachRoute.values()) {
            var key=ReachFieldSurvey.regionKey(r);
            if (!data.contains(key)) { unknown++; continue; }
            if (written>0 && written%3==0) {
                pages.add(page(regions));
                regions=Component.translatable("archive.hotsteel.chart_regions");
            }
            written++;
            boolean field=data.contains("FieldKnown_"+r.id);
            var at=BlockPos.of(data.getLong(field?"FieldKnown_"+r.id:key));
            regions.append("\n\n").append(Component.translatable("archive.hotsteel.chart_place",
                Component.translatable(r.key("region")),at.getX(),at.getZ()));
        }
        if (unknown!=0) regions.append("\n\n").append(Component.translatable("archive.hotsteel.chart_unknown",unknown));
        pages.add(page(regions));
        if (data.contains("ArchiveSite")) {
            var at=BlockPos.of(data.getLong("ArchiveSite"));
            var base=Component.translatable("archive.hotsteel.chart_archive",at.getX(),at.getY(),at.getZ(),
                Integer.bitCount(ArchiveJournal.wings(data)));
            var wind=Component.translatable("archive.hotsteel.chart_wings",state(data,0),state(data,1),state(data,2),state(data,3));
            pages.add(page(base));pages.add(page(wind));
            if (data.getBoolean("ArchiveComplete")) pages.add(page(Component.translatable("archive.hotsteel.record")));
        } else pages.add(page(Component.translatable("archive.hotsteel.chart_hidden")));
        if (data.getBoolean("ArchiveAwarded")) {
            if (!data.contains("KilnSite")) pages.add(page(com.hotsteel.kiln.Kiln.text("chart_hidden")));
            else {
                var at=BlockPos.of(data.getLong("KilnSite")).above(33);
                pages.add(page(com.hotsteel.kiln.Kiln.text("chart_found",at.getX(),at.getY(),at.getZ(),data.getInt("KilnDepth"),
                    com.hotsteel.kiln.Kiln.text(data.getBoolean("KilnWon")?"chart_won":"chart_open"))));
            }
        }
        if(data.getBoolean("KilnWon")&&data.getBoolean("ArchiveAwarded"))
            pages.add(0,page(com.hotsteel.wayline.Wayline.text("chapter").append("\n\n")
                .append(com.hotsteel.wayline.Wayline.text(com.hotsteel.wayline.Wayline.journal(data)))));
        if(data.getBoolean("WaylineAwarded"))
            pages.add(0,page(com.hotsteel.finale.LastBell.page(data)));
        sendPages(p,pages);
    }
    public static void sendBook(ServerPlayer p,List<Component> pages){
        if(!ServerPlayNetworking.canSend(p,TYPE)){ArchiveJournal.say(p,"client_required");return;}
        sendPages(p,pages.stream().map(ArchiveChartPayload::page).toList());
    }
    private static void sendPages(ServerPlayer p,List<Filterable<Component>> pages){
        var book=new ItemStack(Items.WRITTEN_BOOK);
        book.set(DataComponents.WRITTEN_BOOK_CONTENT,new WrittenBookContent(Filterable.passThrough(""),"",0,List.copyOf(pages),true));
        ServerPlayNetworking.send(p,new ArchiveChartPayload(book));
    }
    static Filterable<Component> page(Component s) { return Filterable.passThrough(s); }
    private static String state(net.minecraft.nbt.CompoundTag tag,int i) { return (ArchiveJournal.wings(tag)&(1<<i))!=0?"●":"○"; }
}
