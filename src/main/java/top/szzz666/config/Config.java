package top.szzz666.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.Yaml;
import top.szzz666.Main;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Map;

import static top.szzz666.tools.FileUtil.isFolder;
import static top.szzz666.tools.FileUtil.loadRecourseFromJarByFolder;

public class Config {
    //    public static String ConfigPath = "src/main/resources/";
    private static final Logger logger = LoggerFactory.getLogger(Config.class);

    public static String ip;
    public static int port;


    public static void loadConfig() {
//        if (!isFolder("/public")) {
//            try {
//                loadRecourseFromJarByFolder("/public", "./public", Main.class);
//            } catch (IOException e) {
//                logger.error("初始化静态文件失败");
//            }
//        }
        if (!isFolder("/config.yml")) {
            try {
                loadRecourseFromJarByFolder("/config.yml", "./", Main.class);
            } catch (IOException e) {
                logger.error("初始化配置文件失败");
            }
        }
        try (InputStream inputStream = new FileInputStream("config.yml")) {
            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(inputStream);

            // 更安全的获取值方式
            ip = data.containsKey("ip") ? (String) data.get("ip") : "0.0.0.0";
            port = data.containsKey("port") ? (int) data.get("port") : 8080;
        } catch (FileNotFoundException e) {
            logger.error("配置文件不存在: {}", "config.yml", e);
        } catch (IOException e) {
            logger.error("读取配置文件时发生IO异常", e);
        } catch (Exception e) {
            logger.error("解析配置文件时发生错误", e);
        }
    }
}
