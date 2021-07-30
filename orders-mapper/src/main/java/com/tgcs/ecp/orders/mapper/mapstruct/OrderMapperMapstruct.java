package com.tgcs.ecp.orders.mapper.mapstruct;

import com.tgcs.ecp.framework.mapper.mappers.CommonMapperMapStruct;
import com.tgcs.ecp.framework.mapper.mappers.CurrencyMapperContext;
import com.tgcs.ecp.framework.mapper.mappers.CurrencyMapperContextImpl;
import com.tgcs.ecp.items.mapper.CatalogItemMapper;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.model.OrderDto;
import com.tgcs.ecp.orders.model.OrderItemDto;
import com.tgcs.ecp.orders.model.OrderPaymentDto;
import com.tgcs.ecp.orders.model.OrderTotalDto;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;

import java.util.ArrayList;
import java.util.List;


@Mapper(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT, uses = {CommonMapperMapStruct.class, CatalogItemMapper.class,
    EntryMethodMapperMapstruct.class})
public interface OrderMapperMapstruct extends OrderMapper
{
  @Mapping(target = "orderId", source = "id.value")
  @Mapping(target = "currencyCode", source = "currency")
  OrderDto convertToDto(Order order);

  @Mapping(target = "orderItemId", source = "id.value")
  @Mapping(target = "parentOrderItemId", source = "parentOrderItemId.value")
  @Mapping(target = "currencyCode", source = "currency")
  OrderItemDto convertToDto(OrderItem item);

  @Mapping(target = "orderPaymentId", source = "id.value")
  @Mapping(target = "tender.tenderId", source = "tender.tenderId.value")
  OrderPaymentDto convertToDto(OrderPayment payment);

  @Mapping(target = "currencyCode", source = "currency")
  OrderTotalDto convertToDto(OrderTotal total);

  default Order convertToEntity(OrderDto order)
  {
    return convertToEntity(order, new CurrencyMapperContextImpl(order.getCurrencyCode()));
  }

  @Mapping(target = "currency", source = "currencyCode")
  Order convertToEntity(OrderDto order, @Context CurrencyMapperContext currencyMapperContext);

  @Mapping(target = "catalogItem", source = "item")
  @Mapping(target = "currency", source = "item.currencyCode")
  OrderItem convertToEntity(OrderItemDto item, @Context CurrencyMapperContext currencyMapperContext);

  OrderPayment convertToEntity(OrderPaymentDto payment, @Context CurrencyMapperContext currencyMapperContext);

  @Mapping(target = "currency", source = "currencyCode")
  OrderTotal convertToEntity(OrderTotalDto total, @Context CurrencyMapperContext currencyMapperContext);

  // region OrderPayments

  default List<OrderPaymentDto> mapPaymentsToDto(OrderPayments payments)
  {
    List<OrderPaymentDto> paymentsDto = new ArrayList<>();

    if (payments != null)
    {
      for (OrderPayment payment : payments.getPayments())
      {
        paymentsDto.add(convertToDto(payment));
      }
    }

    return paymentsDto;
  }


  default OrderPayments mapPaymentsFromDto(List<OrderPaymentDto> paymentsDto, @Context CurrencyMapperContext currencyMapperContext)
  {
    var payments = new OrderPayments(currencyMapperContext.getCurrency());

    if (paymentsDto != null)
    {
      for (OrderPaymentDto paymentDto : paymentsDto)
      {
        payments.addPayment(convertToEntity(paymentDto, currencyMapperContext));
      }
    }

    return payments;
  }

  // endregion

  // region OrderItems

  default List<OrderItemDto> mapItemsToDto(OrderItems items)
  {
    List<OrderItemDto> itemsDto = new ArrayList<>();

    if (items != null)
    {
      for (OrderItem item : items.getItems())
      {
        itemsDto.add(convertToDto(item));
      }
    }
    return itemsDto;
  }

  default OrderItems mapItemsFromDto(List<OrderItemDto> itemsDto, @Context CurrencyMapperContext currencyMapperContext)
  {
    OrderItems items = new OrderItems(currencyMapperContext.getCurrency());

    if (itemsDto != null)
    {
      for (OrderItemDto itemDto : itemsDto)
      {
        items.addOrderItem(convertToEntity(itemDto, currencyMapperContext));
      }
    }
    return items;
  }

  // endregion
}
