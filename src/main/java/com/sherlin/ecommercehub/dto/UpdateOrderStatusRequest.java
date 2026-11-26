package com.sherlin.ecommercehub.dto;

import com.sherlin.ecommercehub.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
        @NotNull OrderStatus status
        ) {

}
