package com.project.home_system.dto;

public enum DockerAction {

    START("start"),
    STOP("stop"),
    RESTART("restart");

    private final String value;

    DockerAction(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}