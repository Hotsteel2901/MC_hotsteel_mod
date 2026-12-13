package com.hotsteel.client;

import com.hotsteel.frontier.ReachRoute;
import com.hotsteel.wayline.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import java.util.*;

public final class WaylineMapScreen extends Screen {
    private static final int[] COLORS={0xff83dc9b,0xffb897e6,0xff86ddeb,0xffe79d72,0xffedce77};
    private final SurveySnapshot map;
    private final Screen journal;
    private int left, top, w,h;
    private double x,z,scale=2;
    private int selected=-1;
    WaylineMapScreen(SurveySnapshot map,Screen journal) {
        super(Wayline.text("map_title")); this.map=map; this.journal=journal;
        center();
    }
    private void center(){
        var location=map.current()!=null?map.current():map.pins().isEmpty()?BlockPos.ZERO:map.pins().getFirst().at();
        x=location.getX();z=location.getZ();
    }
    @Override protected void init() {
        left=18; top=31; w=width-36; h=height-96;
        int by=height-26;
        int button=Math.max(40,Math.min(94,(width-40)/5));
        addRenderableWidget(Button.builder(Wayline.text("map_center"),b->center()).bounds(left,by,button,20).build());
        addRenderableWidget(Button.builder(Wayline.text("map_prev"),b->cycle(-1)).bounds(left+button+3,by,button,20).build());
        addRenderableWidget(Button.builder(Wayline.text("map_next"),b->cycle(1)).bounds(left+(button+3)*2,by,button,20).build());
        if(journal!=null)addRenderableWidget(Button.builder(Wayline.text("map_book"),b->minecraft.setScreen(journal))
             .bounds(left+(button+3)*3,by,button,20).build());
    }
    private void cycle(int d){
        if(map.pins().isEmpty())return;
        selected=selected<0?(d>0?0:map.pins().size()-1):Math.floorMod(selected+d,map.pins().size());
        var at=map.pins().get(selected).at();x=at.getX();z=at.getZ();
    }
    private int sx(double v){return left+w/2+(int)Math.round((v-x)/scale);}
    private int sy(double v){return top+h/2+(int)Math.round((v-z)/scale);}
    private int color(int id){return id<10?COLORS[id%5]:id==12?0xfff2a94f:0xfff1dcca;}
    static Component label(int id) {
        if(id<5)return Component.translatable(ReachRoute.values()[id].key("region"));
        if(id<10)return Wayline.text("map_survey",Component.translatable(ReachRoute.values()[id%5].key("region")));
        return Wayline.text("pin"+id);
    }
    // Screen.render draws the default post-blur before widgets. This opaque screen has
    // already painted its background and map, so prevent vanilla from blurring our own text.
    @Override public void renderBackground(GuiGraphics graphics,int mouseX,int mouseY,float dt){}
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        g.fill(0,0,width,height,0xff171721);
        g.drawCenteredString(font,title,width/2,9,0xfff2ba7d);
        g.fill(left-1,top-1,left+w+1,top+h+1,0xff755e55);
        g.fill(left,top,left+w,top+h,0xff252332);
        g.enableScissor(left,top,left+w,top+h);
        int spacing=scale<2?32:scale<7?64:scale<14?128:256;
        double loX=x-w*scale/2, loZ=z-h*scale/2;
        for(double v=Math.floor(loX/spacing)*spacing;v<x+w*scale/2;v+=spacing)g.vLine(sx(v),top,top+h,0xff3b3a49);
        for(double v=Math.floor(loZ/spacing)*spacing;v<z+h*scale/2;v+=spacing)g.hLine(left,left+w,sy(v),0xff3b3a49);
        int index=0;
        for(var pin:map.pins()){
            int px=sx(pin.at().getX()),py=sy(pin.at().getZ()),c=color(pin.kind());
            if(selected==index)g.fill(px-6,py-6,px+7,py+7,0xff5c4b4e);
            if(pin.kind()<5)g.fill(px-2,py-2,px+3,py+3,c);
            else {
                g.fill(px-1,py-4,px+2,py+5,c);g.fill(px-4,py-1,px+5,py+2,c);
            }
            index++;
        }
        if(map.current()!=null){
            int px=sx(map.current().getX()),py=sy(map.current().getZ());
            double rad=Math.toRadians(map.yaw());
            for(int i=1;i<=9;i++){
                int a=px-(int)Math.round(Math.sin(rad)*i),b=py+(int)Math.round(Math.cos(rad)*i);
                g.fill(a-1,b-1,a+2,b+2,0xfffbfbff);
            }
            g.fill(px-2,py-2,px+3,py+3,0xffffffff);
        }
        g.drawString(font,Wayline.text("north"),left+6,top+6,0xffe4ddc9);
        g.disableScissor();
        int hover=hit(mx,my), shown=hover>=0?hover:selected;
        if(shown>=0){
            var p=map.pins().get(shown);var at=p.at();
            g.drawString(font,Wayline.text("map_at",label(p.kind()),at.getX(),at.getZ()),left,top+h+8,color(p.kind()));
        } else g.drawString(font,Wayline.text(map.current()==null?"map_other_dim":"map_help"),left,top+h+8,0xffccc3ca);
        g.drawString(font,Wayline.text("map_legend",map.progress(),spacing),left,top+h+21,0xffccc3ca);
        super.render(g,mx,my,dt);
    }
    private boolean inside(double a,double b){return a>=left&&a<left+w&&b>=top&&b<top+h;}
    private int hit(double a,double b) {
        if(!inside(a,b))return -1;
        int best=-1;double distance=49;
        for(int i=0;i<map.pins().size();i++){
            var at=map.pins().get(i).at();
            double nx=sx(at.getX())-a,nz=sy(at.getZ())-b,d=nx*nx+nz*nz;
            if(d<=distance){distance=d;best=i;}
        }
        return best;
    }
    @Override public boolean mouseClicked(double a,double b,int btn){
        if(btn==0&&inside(a,b)){selected=hit(a,b);setDragging(true);return true;}
        return super.mouseClicked(a,b,btn);
    }
    @Override public boolean mouseDragged(double a,double b,int btn,double dx,double dy){
        if(btn==0&&isDragging()&&inside(a,b)){
            x=Math.clamp(x-dx*scale,-30000000,30000000);z=Math.clamp(z-dy*scale,-30000000,30000000);return true;
        }
        return super.mouseDragged(a,b,btn,dx,dy);
    }
    @Override public boolean mouseReleased(double a,double b,int btn){
        if(btn==0&&isDragging()){setDragging(false);return true;}
        return super.mouseReleased(a,b,btn);
    }
    @Override public boolean mouseScrolled(double a,double b,double dx,double dy){
        if(!inside(a,b)||dy==0)return false;
        double nx=Math.clamp(scale*(dy>0?.70:1.43),.35,38), fromX=a-(left+w/2),fromZ=b-(top+h/2);
        x+=fromX*(scale-nx);z+=fromZ*(scale-nx);scale=nx; return true;
    }
    @Override public boolean isPauseScreen(){return false;}
}
