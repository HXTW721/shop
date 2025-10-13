package com.shopping.user.controller;

public class PrintRequestThreadInfo {
    public static void printRequestThreadInfo(){
        System.out.println("线程ID"+Thread.currentThread().getId());
        System.out.println("线程名称"+Thread.currentThread().getName());
    }

}
