package com.example.com.transporte.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CombustibleRequest {
    private Long vehiculoId;
    private BigDecimal litros;
    private BigDecimal costo;
}
