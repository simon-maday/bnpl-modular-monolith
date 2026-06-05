package com.maday.bnpl.common.dto;

import java.math.BigDecimal;

public record OrderDTO(Long id, Long userId, BigDecimal amount) {
}
