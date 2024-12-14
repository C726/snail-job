package com.aizuda.snailjob.server.web.service.impl;

import cn.hutool.core.util.StrUtil;
import com.aizuda.snailjob.server.web.model.request.RunPythonRequestVO;
import com.aizuda.snailjob.server.web.service.PythonService;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Service
public class PythonServiceImpl implements PythonService {

    private static final String workdir = "/Users/zhangshuguang/";

    @Override
    public boolean runPython(RunPythonRequestVO requestVO) {
        return execPython(requestVO);
    }

    public boolean execPython(RunPythonRequestVO requestVO) {
        try {

            String command = requestVO.getCommand();

            String[] split = command.split("&&");
            // Python 脚本路径
            String pythonScriptPath = workdir + StrUtil.SLASH + requestVO.getPythonPath();
            String pythonScriptTxt = workdir + StrUtil.SLASH + StrUtil.replaceFirst(requestVO.getPythonPath(), "main.py", "requirements.txt");

            // 构建命令
            ProcessBuilder pipBuilder = new ProcessBuilder(split[0], pythonScriptTxt);
            pipBuilder.redirectErrorStream(true);

            // 启动进程
            Process pipProcess = pipBuilder.start();

            printProcessOutput(pipProcess);

            // 等待脚本执行结束
            int pipExitCode = pipProcess.waitFor();
            if (pipExitCode != 0) {
                System.out.println("Script exited with code: " + pipExitCode);
                return false;
            }
            // 构建命令
            ProcessBuilder processBuilder = new ProcessBuilder(split[1], pythonScriptPath);
            processBuilder.redirectErrorStream(true);

            // 启动进程
            Process process = processBuilder.start();

            printProcessOutput(process);

            // 等待脚本执行结束
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                System.out.println("Script exited with code: " + exitCode);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return true;
    }

    private static void printProcessOutput(Process process) throws IOException {
        // 获取脚本输出
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        String line;
        while ((line = reader.readLine()) != null) {
            System.out.println(line);
        }
    }
}
