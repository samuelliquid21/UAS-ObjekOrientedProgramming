package com.mallfood.util;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

/** Alamat web yang dipakai kiosk/panel saat menampilkan URL ke pengguna. */
public final class AppUrl {
    private static final int PORT = 8080;

    private AppUrl() {
    }

    public static String base() {
        String env = System.getenv("MALLFOOD_BASE_URL");
        if (env != null && !env.isBlank()) {
            return env.endsWith("/") ? env.substring(0, env.length() - 1) : env;
        }
        String ip = cariIpLokal();
        return "http://" + (ip == null ? "localhost" : ip) + ":" + PORT;
    }

    public static String resto(String kodeResto) {
        return base() + "/r/" + kodeResto;
    }

    public static String antrean(String kodeResto) {
        return base() + "/antrean/" + kodeResto;
    }

    private static String cariIpLokal() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback()) {
                    continue;
                }
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();
                    if (address instanceof Inet4Address && address.isSiteLocalAddress()) {
                        return address.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {
            // Fallback ke localhost.
        }
        return null;
    }
}
