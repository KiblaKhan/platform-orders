package com.tgcs.ecp.orders.mapper.mapstruct;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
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
import java.util.List;

@Mapper(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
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

  //region utility methods for CurrencyAmount

  default CurrencyAmount map(CurrencyAmountDto amount)
  {
    return (amount == null) ? CurrencyAmount.newBuilder().build() :
            CurrencyAmount.newBuilder().currency(Currency.getInstance(amount.getCurrencyCode())).amount(amount.getAmount()).build();
  }

  @Mapping(target = "scale", ignore = true)
  default BigDecimal map(CurrencyAmount value)
  {
    return (value != null) ? value.getAmount() : null;
  }

  @Mapping(target = "currencyCode", source = "currency.currencyCode")
  CurrencyAmountDto mapToCurrencyDto(CurrencyAmount amount);

  @Mapping(source = ".", target = "amount")
  @Mapping(target = "currency", ignore = true)
  CurrencyAmount mapToCurrency(BigDecimal amount);


  default List<NLSTextDto> mapNlsToDto(NLSText value)
  {
    var list =  new ArrayList<NLSTextDto>();

    if (value != null)
    {
      value.getTranslations()
              .forEach(x -> list.add(NLSTextDto.builder().text(x.getText()).languageCode(x.getLanguageCode()).build()));
    }

    return list;
  }

  default NLSText mapNlsDtoToNls(List<NLSTextDto> value)
  {
    var response = NLSText.newBuilder().build();

    value.forEach(x -> response.addTranslation(x.getLanguageCode(), x.getText()));

    return response;
  }



  //endregion

}
