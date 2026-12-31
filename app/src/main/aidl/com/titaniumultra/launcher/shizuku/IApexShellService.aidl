package com.titaniumultra.launcher.shizuku;

interface IApexShellService {
    void destroy() = 16777114;
    String execCommand(String command) = 1;
    int getUid() = 2;
}
