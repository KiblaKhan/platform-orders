package com.tgcs.ecp.orders.mapper.mapstruct;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.domain.ids.CatalogId;
import com.tgcs.ecp.orders.domain.ids.ItemId;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.ids.TenderId;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.model.CurrencyAmountDto;
import com.tgcs.ecp.orders.model.ItemDto;
import com.tgcs.ecp.orders.model.NLSTextDto;
import com.tgcs.ecp.orders.model.OrderDto;
import com.tgcs.ecp.orders.model.OrderItemDto;
import com.tgcs.ecp.orders.model.OrderPaymentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Mapper(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
public interface OrderMapperMapstruct extends OrderMapper
{
  @Mapping(target = "orderId", source = "id")
  OrderDto convertToDto(Order order);

  @Mapping(target = "orderItemId", source = "id")
  OrderItemDto convertToDto(OrderItem item);

  @Mapping(target = "orderPaymentId", source = "id")
  OrderPaymentDto convertToDto(OrderPayment payment);

  @Mapping(target = "orderId", source = "orderId")
  Order convertToEntity(OrderDto order);

  @Mapping(target = "orderItemId", source = "orderItemId")
  @Mapping(target = "catalogItem", source = "item")
  OrderItem convertToEntity(OrderItemDto item);

  @Mapping(target = "orderPaymentId", source = "orderPaymentId")
  OrderPayment convertToEntity(OrderPaymentDto payment);

  @Mapping(target = "isDepositItem", source = "depositItem")
  @Mapping(target = "salesUnitOfMeasure", source = "salesUnitOfMeasure.uom")
  ItemDto itemToItemDto(CatalogItem catalogItem);

  @Mapping(target = "depositItem", source = "isDepositItem")
  @Mapping(target = "salesUnitOfMeasure.uom", source = "salesUnitOfMeasure")
  CatalogItem itemDtoToItem(ItemDto itemDto);

  //region utility methods for IDs
  @Mapping(target = "value", source = ".")
  default OrderId convertStringToOrderId(String value)
  {
    return new OrderId(value);
  }

  @Mapping(target = ".", source = "value")
  default String convertOrderIdToString(OrderId value)
  {
    return value.getValue();
  }

  @Mapping(target = "value", source = ".")
  default OrderItemId convertStringToOrderItemId(String value)
  {
    return new OrderItemId(value);
  }

  @Mapping(target = ".", source = "value")
  default String convertOrderItemIdToString(OrderItemId value)
  {
    return value.getValue();
  }

  @Mapping(target = "value", source = ".")
  default OrderPaymentId convertStringToOrderPaymentId(String value)
  {
    return new OrderPaymentId(value);
  }

  @Mapping(target = "value", source = ".")
  default String convertOrderPaymentIdToString(OrderPaymentId value)
  {
    return value.getValue();
  }

  @Mapping(target = "value", source = ".")
  default TenderId convertStringToTenderId(String value)
  {
    return new TenderId(value);
  }

  @Mapping(target = ".", source = "value")
  default String convertTenderIdToString(TenderId value)
  {
    return value.getValue();
  }

  @Mapping(target = "value", source = ".")
  default ItemId convertStringToItemId(String value)
  {
    return new ItemId(value);
  }

  @Mapping(target = ".", source = "value")
  default String convertItemIdToString(ItemId value)
  {
    return value.getValue();
  }

  @Mapping(target = "value", source = ".")
  default CatalogId convertStringToCatalogId(String value)
  {
    return new CatalogId(value);
  }

  @Mapping(target = ".", source = "value")
  default String convertCatalogIdToString(CatalogId value)
  {
    return value.getValue();
  }

  //endregion

  // region for OrderPayments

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


  default OrderPayments mapPaymentsFromDto(List<OrderPaymentDto> paymentsDto)
  {
    var payments = new OrderPayments();

    if (paymentsDto != null)
    {
      for (OrderPaymentDto paymentDto : paymentsDto)
      {
        payments.addPayment(convertToEntity(paymentDto));
      }
    }

    return payments;

  }

  // endregion

  // region for OrderItems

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

  default OrderItems mapItemsFromDto(List<OrderItemDto> itemsDto)
  {
    OrderItems items = new OrderItems();

    if (itemsDto != null)
    {
      for (OrderItemDto itemDto : itemsDto)
      {
        items.addOrderItem(convertToEntity(itemDto));
      }
    }
    return items;
  }

  // endregion

  //region utility methods for CurrencyAmount
  default CurrencyAmount mapFromDto(CurrencyAmountDto amountDto)
  {
    return new CurrencyAmount(Currency.getInstance(!Objects.isNull(amountDto.getCurrencyCode()) ? amountDto.getCurrencyCode() : "EUR"),
            amountDto.getAmount());
  }

  default CurrencyAmountDto mapToDto(CurrencyAmount amount)
  {
    return CurrencyAmountDto.builder()
            .currencyCode(amount.getCurrency().getCurrencyCode())
            .amount(amount.getAmount())
            .build();
  }

  @Mapping(target = "scale", ignore = true)
  default BigDecimal map(CurrencyAmount value)
  {
    return (value != null) ? value.getAmount() : null;
  }


  default CurrencyAmount map(BigDecimal value)
  {
    return (value != null) ? new CurrencyAmount(Currency.getInstance("EUR"), value) : new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
  }


  //endregion

  // region NLSText

  default Map<String, NLSTextDto> mapNlsToDto(NLSText value)
  {
    var map =  new HashMap<String, NLSTextDto>();

    if (value != null)
    {
      value.getTranslations()
              .forEach((k, v) -> map.put(k, NLSTextDto.builder().text(v.getText()).languageCode(v.getLocale()).build()));
    }

    return map;
  }

  default NLSText mapNlsDtoToNls(Map<String, NLSTextDto> value)
  {
    var response = NLSText.newBuilder().build();

    value.forEach((k, v) -> response.addTranslation(v.getLanguageCode(), v.getText()));

    return response;
  }


  //endregion

}
