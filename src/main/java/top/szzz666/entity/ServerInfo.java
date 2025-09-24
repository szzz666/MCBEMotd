package top.szzz666.entity;

import com.google.gson.Gson;

public class ServerInfo {
    public boolean online = false;
    public String type = "unknown";
    public String motd;
    public String protocol;
    public String version;
    public int players_online;
    public int players_max;
    public String level_name;
    public String gamemode;
    public int ping_time;

    public String toJson(){
        return new Gson().toJson(this);
    }
}
