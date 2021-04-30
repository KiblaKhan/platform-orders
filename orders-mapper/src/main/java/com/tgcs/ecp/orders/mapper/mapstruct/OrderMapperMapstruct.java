package com.tgcs.ecp.orders.mapper.mapstruct;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.model.ItemDto;
import com.tgcs.ecp.orders.model.OrderDto;
import com.tgcs.ecp.orders.model.OrderItemDto;
import com.tgcs.ecp.orders.model.OrderPaymentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface OrderMapperMapstruct extends OrderMapper
{
  @Mapping(target = "orderId", source = "id")
  OrderDto convertToDto(Order order);

  @Mapping(target = "orderItemId", source = "id")
  OrderItemDto convertToDto(OrderItem item);

  @Mapping(target = "orderPaymentId", source = "id")
  @Mapping(target = "authorizedAmount", source = "authorizedAmount.amount")
  OrderPaymentDto convertToDto(OrderPayment payment);

  @Mapping(target = "id", source = "orderId")
  Order convertToEntity(OrderDto order);

  @Mapping(target = "id", source = "orderItemId")
  OrderItem convertToEntity(OrderItemDto item);

  @Mapping(target = "id", source = "orderPaymentId")
  @Mapping(target = "authorizedAmount.amount", source = "authorizedAmount")
  OrderPayment convertToEntity(OrderPaymentDto payment);

  @Mapping(target = "isDepositItem", source = "depositItem")
  @Mapping(target = "salesUnitOfMeasure", source = "salesUnitOfMeasure.uom")
  ItemDto itemToItemDto(CatalogItem catalogItem);

  @Mapping(target = "depositItem", source = "isDepositItem")
  @Mapping(target = "salesUnitOfMeasure.uom", source = "salesUnitOfMeasure")
  CatalogItem itemDtoToItem(ItemDto itemDto);

  //region utility methods for Collections
  List<OrderItem> orderItemDtoToOrderItem(List<OrderItemDto> itemsDto);

  List<OrderItemDto> orderItemToOrderItemDto(List<OrderItem> items);

  List<OrderPayment> orderPaymentDtoToOrderPayment(List<OrderPaymentDto> paymentsDto);

  List<OrderPaymentDto> orderPaymentToOrderPaymentDto(List<OrderPayment> payments);
  //endregion

  //region utility methods for IDs

  @Mapping(source = ".", target = "value")
  default OrderId convertStringToOrderId(String value)
  {
    return new OrderId(value);
  }

  @Mapping(source = "value", target = ".")
  default String convertOrderIdToString(OrderId value)
  {
    return value.getValue();
  }

  @Mapping(source = ".", target = "value")
  default OrderItemId convertStringToOrderItemId(String value)
  {
    return new OrderItemId(value);
  }

  @Mapping(source = "value", target = ".")
  default String convertOrderItemIdToString(OrderItemId value)
  {
    return value.getValue();
  }

  @Mapping(source = ".", target = "value")
  default OrderPaymentId convertStringToOrderPaymentId(String value)
  {
    return new OrderPaymentId(value);
  }

  @Mapping(source = "value", target = ".")
  default String convertOrderPaymentIdToString(OrderPaymentId value)
  {
    return value.getValue();
  }

  //endregion

  //region utility methods for CurrencyAmount

  @Mapping(source = ".", target = "amount")
  default CurrencyAmount convertBigDecimalToCurrencyAmount(BigDecimal amount)
  {
    if (amount != null)
    {
      return new CurrencyAmount().setAmount(amount);
    }
    else
    {
      return null;
    }
  }

  @Mapping(source = "amount", target = ".")
  default BigDecimal convertCurrencyAmountToBigDecimal(CurrencyAmount amount)
  {
    if (amount != null)
    {
      return amount.getAmount();
    }
    else
    {
      return null;
    }

  }

  //endregion

}
