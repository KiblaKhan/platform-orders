package com.tgcs.ecp.orders.mapper;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Item;
import com.tgcs.ecp.orders.domain.valueobjects.UnitOfMeasure;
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
  @Mapping(target = "orderId", ignore = true)
  OrderDto convertToDto(Order order);

  @Mapping(target = "id", ignore = true)
  Order convertToEntity(OrderDto order);

  //region Collections Utility methods
  List<OrderItem> orderItemDtoToOrderItem(List<OrderItemDto> itemsDto);

  @Mapping(target = "id", ignore = true)
  List<OrderItemDto> orderItemToOrderItemDto(List<OrderItem> items);

  List<OrderPayment> orderPaymentDtoToOrderPayment(List<OrderPaymentDto> paymentsDto);

  List<OrderPaymentDto> orderPaymentToOrderPaymentDto(List<OrderPayment> payments);

  //endregion

  @Mapping(source = "depositItem", target = "isDepositItem")
  ItemDto ItemToItemDto(Item item);

  @Mapping(source = "isDepositItem", target = "depositItem")
  Item ItemDtoToItem(ItemDto itemDto);

  @Mapping(target = "orderItemId", source = "id")
  OrderItemDto convertToDto(OrderItem item);

  @Mapping(target = "id", source = "orderItemId")
  OrderItem convertToEntity(OrderItemDto item);

  @Mapping(target = "orderPaymentId", source = "id")
  OrderPaymentDto convertToDto(OrderPayment payment);

  @Mapping(target = "id", source = "orderPaymentId")
  OrderPayment convertToEntity(OrderPaymentDto payment);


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

  @Mapping(source = ".", target = "uom")
  default UnitOfMeasure convertStringToUom(String uom)
  {
    return new UnitOfMeasure().setUom(uom);
  }

  @Mapping(source = "uom", target = ".")
  default String convertUomToString(UnitOfMeasure uom)
  {
    return uom.getUom();
  }



}
