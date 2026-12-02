package xyz.n501yhappy.carryyou.services;

import org.bukkit.ChatColor;
import org.bukkit.configuration.Configuration;

public class MessageService {
    private static MessageService instance;

    private Configuration langConfig;

    public MessageService(){
        instance = this;
    }

    public static MessageService getInstance(){
        return instance;
    }

    public void setLangConfig(Configuration langConfig) {
        this.langConfig = langConfig;
    }

    public String getMessage(String path,Object ...vars){
        String msg = langConfig == null ? path : langConfig.getString(path, path);
        return buildString(msg,vars);
    }

    private String buildString(String s,Object ...vars){
        if(vars != null) s = s.formatted(vars);
        s = color(s);
        return s;
    }

    private String color(String text) {
        if (text == null) return "";
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
