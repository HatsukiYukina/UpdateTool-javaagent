package org.example;

import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinBase;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.ptr.IntByReference;

import java.io.IOException;

public class WindowsProcess {
    public static int executeAndWait(String command) {
        Kernel32 kernel32 = Kernel32.INSTANCE;
        WinBase.STARTUPINFO startupInfo = new WinBase.STARTUPINFO();
        WinBase.PROCESS_INFORMATION processInfo = new WinBase.PROCESS_INFORMATION();

        startupInfo.write();

        WinDef.DWORD creationFlags = new WinDef.DWORD(WinBase.CREATE_NO_WINDOW);
        Pointer environment = null;

        boolean success = kernel32.CreateProcess(
                null,                   //应用程序名
                command,                //命令行
                null,                   //进程安全属性
                null,                   //线程安全属性
                false,                  //是否继承句柄
                creationFlags,          //创建标志
                null,                   //环境变量
                null,                   //当前目录
                startupInfo,            //启动信息
                processInfo             //进程信息
        );

        if (!success) {
            int errorCode = kernel32.GetLastError();
            System.err.println("WARN:创建进程失败,错误码 -> " + errorCode);
            return -1;
        }

        int waitResult = kernel32.WaitForSingleObject(
                processInfo.hProcess,
                Kernel32.INFINITE
        );

        //退出码
        IntByReference exitCodeRef = new IntByReference();
        kernel32.GetExitCodeProcess(processInfo.hProcess, exitCodeRef);
        int exitCode = exitCodeRef.getValue();

        //关闭句柄
        kernel32.CloseHandle(processInfo.hProcess);
        kernel32.CloseHandle(processInfo.hThread);

        return exitCode;
    }

    //ProcessBuilder模式,备用
    public static int executeWithProcessBuilder(String command) {
        try {
            Process process = new ProcessBuilder("cmd.exe", "/c", command).start();
            return process.waitFor();
        } catch (IOException | InterruptedException e) {
            System.err.println("WARN:执行命令出错 ->" + e.getMessage());
            return -1;
        }
    }
}
