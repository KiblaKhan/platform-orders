package com.tgcs.ecp.orders.domain.valueobjects;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.orders.text.OrdersText;
import org.apache.commons.lang3.math.NumberUtils;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class OrderItemInputAttributes
{
  private Map<String, String> inputAttributes;

  public OrderItemInputAttributes(Map<String, String> inputAttributes)
  {
    if (inputAttributes != null)
    {
      validateInput(inputAttributes);
      this.inputAttributes = new HashMap<>(inputAttributes);
    }
    else
    {
      this.inputAttributes = new HashMap<>();
    }
  }

  public boolean hasInputKey(String key)
  {
    return (inputAttributes.containsKey(key));
  }

  public String getInputKey(String key)
  {
    return inputAttributes.getOrDefault(key, null);
  }

  public CurrencyAmount getCurrencyAmount(String key)
  {
    Objects.requireNonNull(key);

    return new CurrencyAmount(Currency.getInstance("EUR"),
            new BigDecimal(Objects.requireNonNull(this.getInputKey(key))));
  }


  public enum InputAttributesKeys
  {
    UNIT_PRICE("unitPrice", NumberUtils::isCreatable);

    private final String value;
    private Function<String, Boolean> validator;

    InputAttributesKeys(String value, Function<String, Boolean> validator)
    {
      this.value = value;
      this.validator = validator;
    }

    public String getValue()
    {
      return value;
    }

    public boolean isValid(String value)
    {
      return this.validator.apply(value);
    }

    @Override
    public String toString()
    {
      return value;
    }

  }

  /**
   * Validate the provided input map against the possible key values defined in the enum InputAttributeKeys.
   *
   * @param inputAttributes the map to be validated.
   */
  private void validateInput(Map<String, String> inputAttributes)
  {
    for (var attributeKey : InputAttributesKeys.values())
    {
      if (inputAttributes.containsKey(attributeKey.getValue()))
      {
        if (!attributeKey.isValid(inputAttributes.get(attributeKey.getValue())))
        {
          throw new EcpException(OrdersText.orderAddItemInputAttributesInvalidValue(attributeKey.getValue()));
        }
      }
    }
  }

}
