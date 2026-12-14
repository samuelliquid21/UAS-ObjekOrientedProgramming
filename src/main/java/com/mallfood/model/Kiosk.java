package com.mallfood.model;

import java.time.LocalDateTime;

public class Kiosk {
    private String id;
    private String lokasi;
    private boolean statusOnline;
    private String versi;
    private LocalDateTime lastSeen;

    public Kiosk(String id, String lokasi, boolean statusOnline, String versi, LocalDateTime lastSeen) {
        this.id = id;
        this.lokasi = lokasi;
        this.statusOnline = statusOnline;
        this.versi = versi;
        this.lastSeen = lastSeen;
    }

    public boolean isOnline() {
        return statusOnline;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getLokasi() { return lokasi; }
    public void setLokasi(String lokasi) { this.lokasi = lokasi; }
    public boolean isStatusOnline() { return statusOnline; }
    public void setStatusOnline(boolean statusOnline) { this.statusOnline = statusOnline; }
    public String getVersi() { return versi; }
    public void setVersi(String versi) { this.versi = versi; }
    public LocalDateTime getLastSeen() { return lastSeen; }
    public void setLastSeen(LocalDateTime lastSeen) { this.lastSeen = lastSeen; }
}
