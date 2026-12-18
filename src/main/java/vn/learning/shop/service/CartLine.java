package vn.learning.shop.service;

import vn.learning.shop.entity.Product;

/** Mot dong trong gio hang de hien thi (san pham lay moi tu DB nen gia luon dung). */
public record CartLine(Product product, int quantity) {

    public long subtotal() {
        return product.getPrice() * quantity;
    }
}