package org.example.session02_baitap03.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Xác định thẻ gốc khi trả về định dạng XML
@JacksonXmlRootElement(localName = "Item")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Item {
    private Long id;
    private String name;
    private int quantity;
    private double price;
}