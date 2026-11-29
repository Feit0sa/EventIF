package com.ifce.eventif.util;

import jakarta.servlet.http.HttpServletRequest;

import java.net.URI;

public final class Web {

    private Web() {}

    public static String voltar(HttpServletRequest request, String padrao) {
        String ref = request.getHeader("Referer");
        if (ref == null || ref.isBlank()) return "redirect:" + padrao;
        try {
            URI uri = new URI(ref);
            String path = uri.getRawPath();
            if (path == null || path.isBlank() || path.startsWith("//")) return "redirect:" + padrao;
            return "redirect:" + (uri.getRawQuery() == null ? path : path + "?" + uri.getRawQuery());
        } catch (Exception e) {
            return "redirect:" + padrao;
        }
    }
}