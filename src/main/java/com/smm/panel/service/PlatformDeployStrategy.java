package com.smm.panel.service;

import com.smm.panel.entity.ProjectConfig;

public interface PlatformDeployStrategy {
    boolean supports(String platform);
    
    String getSetupEnvironmentCommand(String version);
    
    String buildDeployCommand(ProjectConfig config, String workingDir, String repoName);
    
    String buildStopCommand(ProjectConfig config, String repoName);
}
