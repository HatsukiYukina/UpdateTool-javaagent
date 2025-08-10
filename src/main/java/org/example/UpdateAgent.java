package org.example;

import java.io.File;
import java.lang.instrument.Instrumentation;

public class UpdateAgent {
    public static void main(String[] args) {
        System.out.println("您正在使用命令行模式，正在尝试拉起更新程序");
        runUpdater();
    }

    //JavaAgent入口
    public static void premain(String agentArgs, Instrumentation inst) {
        System.out.println("正在尝试拉起本地更新程序");
        runUpdater();
    }

    public static void agentmain(String agentArgs, Instrumentation inst) {
        System.out.println("加载中....");
        runUpdater();
    }

    private static void runUpdater() {
        //输出更新程序路径
        String updaterPath = determineUpdatePath();
        System.out.println("更新程序路径 ->" + updaterPath);

        //敢删我的更新程序？肘击他
        if (!new File(updaterPath).exists()) {
            System.err.println("WARN:更新程序不存在!");
            System.exit(1);
        }

        //运行
        System.out.println("正在运行更新程序...");
        int exitCode = WindowsProcess.executeAndWait(updaterPath);

        //处理return值
        System.out.println("更新程序退出码 ->" + exitCode);
        if (exitCode != 0) {
            System.err.println("WARN:更新失败，退出码 ->" + exitCode);
            System.exit(exitCode);
        }

        System.out.println("返回值为0，继续启动minecraft");
    }

    private static String determineUpdatePath() {
        return "update.exe";
    }
}
