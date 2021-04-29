package com.tgcs.ecp.orders.mapper;

import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.model.OrderItemDto;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

public interface OrderItemMapperMapstruct extends OrderItemMapper
{
  // @Mapping(source = "", target = "")
  OrderItemDto convertToDto(OrderItem order);

  // @Mapping(source = "", target = "")
  OrderItem convertToEntity(OrderItemDto order);

  @Mapping(source = ".", target = "amount")
  default CurrencyAmount convertBigDecimalToCurrencyAmount(BigDecimal amount)
  {
    return new CurrencyAmount().setAmount(amount);
  }

  @Mapping(source = "amount", target = ".")
  default BigDecimal convertCurrencyAmountToBigDecimal(CurrencyAmount amount)
  {
    return amount.getAmount();
  }

}
