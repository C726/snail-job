package com.aizuda.snailjob.server.web.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.aizuda.snailjob.common.core.util.StreamUtils;
import com.aizuda.snailjob.server.common.exception.SnailJobServerException;
import com.aizuda.snailjob.server.web.model.request.RunPythonRequestVO;
import com.aizuda.snailjob.server.web.service.PythonService;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PythonServiceImpl implements PythonService {
    private static final String MAIN_PY = "main.py";
    private static final String REQUIREMENTS_TXT = "requirements.txt";

    private static final String workdir = "/Users/zhangshuguang/snail-job-python";

    @Override
    public boolean runPython(RunPythonRequestVO requestVO) {
        if (getStatus()) {
            throw new SnailJobServerException("客户端已经启动");
        }
        new Thread(() -> execPython(requestVO)).start();
        return true;
    }

    @Override
    public boolean stopPython() {
        if (!getStatus()) {
            throw new SnailJobServerException("客户端已经关闭");
        }
        // todo 端口看怎么获取
        killProcessOnPort(17890);
        return false;
    }

    @Override
    public Boolean getStatus() {
        try {
            // 构造 lsof 命令
            ProcessBuilder lsofBuilder = new ProcessBuilder("lsof", "-t", "-i:" + 17890);
            Process lsofProcess = lsofBuilder.start();

            // 获取 lsof 输出 (进程 ID)
            BufferedReader reader = new BufferedReader(new InputStreamReader(lsofProcess.getInputStream()));
            String pid = reader.readLine(); // 获取第一个进程 ID
            if (StrUtil.isNotBlank(pid)) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public void killProcessOnPort(int port) {
        try {
            // 构造 lsof 命令
            ProcessBuilder lsofBuilder = new ProcessBuilder("lsof", "-t", "-i:" + port);
            Process lsofProcess = lsofBuilder.start();

            // 获取 lsof 输出 (进程 ID)
            BufferedReader reader = new BufferedReader(new InputStreamReader(lsofProcess.getInputStream()));
            String pid = reader.readLine(); // 获取第一个进程 ID

            if (pid != null) {
                System.out.println("Found process with PID: " + pid + " on port: " + port);

                // 构造 kill 命令
                ProcessBuilder killBuilder = new ProcessBuilder("kill", "-9", pid);
                Process killProcess = killBuilder.start();

                int killExitCode = killProcess.waitFor(); // 等待命令执行完成
                if (killExitCode == 0) {
                    System.out.println("Successfully killed process with PID: " + pid);
                } else {
                    System.err.println("Failed to kill process with PID: " + pid);
                }
            } else {
                System.out.println("No process found running on port: " + port);
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    public boolean execPython(RunPythonRequestVO requestVO) {
        try {

            String command = requestVO.getCommand();

            String[] split = command.split("&&");

            List<File> dockerfileList = FileUtil.loopFiles(workdir, pathname -> pathname.getName().equals(MAIN_PY) || pathname.getName().endsWith(REQUIREMENTS_TXT));

            List<File> mainFiles = StreamUtils.filter(dockerfileList, file -> file.getName().equals(MAIN_PY) && !file.getPath().contains("packages"));
            Assert.isFalse(mainFiles.isEmpty(), () -> new SnailJobServerException("不存在{}文件", MAIN_PY));
            Assert.isTrue(mainFiles.size() == 1, () -> new SnailJobServerException("存在多个{}}文件", MAIN_PY));


            List<File> requirementsFiles = StreamUtils.filter(dockerfileList, file -> file.getName().equals(REQUIREMENTS_TXT));
            Assert.isFalse(requirementsFiles.isEmpty(), () -> new SnailJobServerException("不存在{}文件", REQUIREMENTS_TXT));
            Assert.isTrue(requirementsFiles.size() == 1, () -> new SnailJobServerException("存在多个{}}文件", REQUIREMENTS_TXT));

            // 构建命令
            List<String> list = Arrays.stream(split[0].split(" ")).map(String::trim).collect(Collectors.toList());
            list.add(requirementsFiles.get(0).getPath());
            ProcessBuilder pipBuilder = new ProcessBuilder(list);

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

            // todo 从数据库读数据
            Map<String, String> env = new HashMap<>();
            env.put("SNAIL_HOST_PORT", "17890");

            // 构建命令
            ProcessBuilder processBuilder = new ProcessBuilder(Lists.newArrayList(split[1].trim(), mainFiles.get(0).getPath()));
            processBuilder.environment().putAll(env);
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
            // todo 主动推送日志到页面
            System.out.println(line);
        }
    }
}
