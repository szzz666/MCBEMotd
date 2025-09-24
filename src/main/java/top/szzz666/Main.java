package top.szzz666;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.szzz666.config.Config;
import top.szzz666.entity.ServerInfo;

import java.net.*;
import java.nio.charset.StandardCharsets;

import static spark.Spark.*;
import static top.szzz666.config.Config.loadConfig;
import static top.szzz666.entity.PacketData.bedrock_data;


public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        loadConfig();
        port(Config.port);
        ipAddress(Config.ip); // 启用 CORS（在所有路由和过滤器之前设置）
        staticFiles.location("/public");
        staticFiles.expireTime(600);
        // 在所有路由之前添加 CORS 头
        before((request, response) -> {
            // 允许所有来源访问（* 表示任意域名）
            response.header("Access-Control-Allow-Origin", "*");
            // 允许的 HTTP 方法
            response.header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            // 允许的请求头
            response.header("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");
        });
        // 处理 OPTIONS 预检请求（对非简单请求如 POST with JSON 是必需的）
        options("/*", (request, response) -> "OK");
        get("/motd", (req, res) -> {
            logger.info("接到来自{}请求", req.ip());
            String ip = req.queryParams("ip");
            int port = req.queryParams("port") == null ? 19132 : Integer.parseInt(req.queryParams("port"));
            logger.info("开始获取 {}:{} 的服务器信息", ip, port);
            ServerInfo serverInfo = getBedrockServerInfo(ip, port);
            logger.info("获取到服务器信息：{}", serverInfo.toJson());
            return serverInfo.toJson();
        });
        logger.info("HTTP服务已启动，访问地址：http://localhost:{}/", Config.port);
        logger.info("HTTP服务已启动，Api地址：http://localhost:{}/motd?ip=服务器IP地址&port=服务器端口", Config.port);
    }


    private static ServerInfo getBedrockServerInfo(String ip, int port) {
        ServerInfo serverInfo = new ServerInfo();
        try {
            DatagramSocket socket = new DatagramSocket();
            socket.setSoTimeout(5000);
            DatagramPacket packet = new DatagramPacket(bedrock_data(), bedrock_data().length, InetAddress.getByName(ip), port);
            Long startTime = System.currentTimeMillis();
            socket.send(packet);
            byte[] buffer = new byte[1024];
            packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);
            Long endTime = System.currentTimeMillis();
            String motd = new String(packet.getData(), 35, packet.getLength(), StandardCharsets.UTF_8);
            String[] motdArray = motd.split(";");
            serverInfo.online = true;
            serverInfo.type = motdArray[0];
            serverInfo.motd = motdArray[1];
            serverInfo.protocol = motdArray[2];
            serverInfo.version = motdArray[3];
            serverInfo.players_online = Integer.parseInt(motdArray[4]);
            serverInfo.players_max = Integer.parseInt(motdArray[5]);
            serverInfo.level_name = motdArray[7];
            serverInfo.gamemode = motdArray[8];
            serverInfo.ping_time = (int) (endTime - startTime);
            socket.close();
        } catch (Exception e) {
            logger.error("无法获取服务器信息");
        }
        return serverInfo;
    }
}