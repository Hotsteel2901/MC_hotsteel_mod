package com.hotsteel.wayline;

/** Integer geometry in station-local coordinates. Both original 5.4 docks are used. */
public final class WaterTransect {
    private WaterTransect() {}
    public enum Distance { TOO_CLOSE, ACCEPT, RESTART }
    public static Distance reading(int x0,int z0,int x1,int z1) {
        long dx=(long)x1-x0,dz=(long)z1-z0;
        long d2=dx*dx+dz*dz;
        return d2<144?Distance.TOO_CLOSE:d2>160000?Distance.RESTART:Distance.ACCEPT;
    }
    /** Which gauge is in reach from the canal, not the walkway or the dry roof? */
    public static int gauge(int x,int y,int z,boolean wet) {
        if(!wet || x < -19 || x > -16 || y < -1 || y > 1)return 0;
        if(Math.abs(z-6)<=2)return 1;
        if(Math.abs(z+2)<=2)return 2;
        return 0;
    }
    public static int advance(int held,int gauge) {
        return held<2 && gauge==held+1 ? held+1 : held;
    }
}
