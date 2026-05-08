package com.enterprise.core.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String cid = request.getHeader(CorrelationIds.HEADER);
    if (cid == null || cid.isBlank()) {
      cid = CorrelationIds.fresh();
    }
    CorrelationIdHolder.set(cid);
    response.setHeader(CorrelationIds.HEADER, cid);
    try {
      filterChain.doFilter(request, response);
    } finally {
      CorrelationIdHolder.clear();
    }
  }
}
