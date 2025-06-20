package com.scube.bx.backend.config;

import com.c4_soft.springaddons.security.oidc.spring.C4MethodSecurityExpressionHandler;
import com.scube.auth.library.ITokenService;

import com.scube.bx.backend.features.comparator.proposal.ProposalService;
import com.scube.bx.backend.features.comparator.quote.QuoteService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;

@Configuration
public class PermissionConfig {
    @Bean
    public static MethodSecurityExpressionHandler methodSecurityExpressionHandler(
            ITokenService tokenService,
            ProposalService proposalService,
            QuoteService quoteService
    ) {
        return new C4MethodSecurityExpressionHandler(() -> new MySecurityExpressionRoot(tokenService, proposalService, quoteService));
    }
}