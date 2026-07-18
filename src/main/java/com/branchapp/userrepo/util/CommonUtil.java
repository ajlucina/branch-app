package com.branchapp.userrepo.util;

public final  class CommonUtil {
    private CommonUtil(){}

    public static Long currentTime() {
        return System.nanoTime();
    }

    public static Long minutesToNano(long minutes){
        return minutes  * 60L * 1_000_000_000L;
    }
}
