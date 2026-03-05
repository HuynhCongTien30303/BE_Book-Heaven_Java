package doancuoiki.db_cnpm.QuanLyNhaSach.services;


import doancuoiki.db_cnpm.QuanLyNhaSach.domain.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqAddItemToCart;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqUpdateToCart;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.CartItemRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.CartRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.CustomerRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ProductRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class CartService {
    private final CartRepository cartRepository;

    private final AccountService accountService;

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;


    public Cart addItemToCart(ReqAddItemToCart reqAddItemToCart) throws AppException {
        Account account = accountService.getUserByEmail(reqAddItemToCart.getEmail());
        if(account == null){
            throw new AppException("Account not found");
        }
            Customer customer = account.getCustomer();
            Cart cart = this.cartRepository.findByCustomer(customer);

            if(cart == null){
                Cart otherCart = new Cart();
                otherCart.setCustomer(customer);
                otherCart.setCount(0);
                otherCart.setSumPrice(0);

                cart = this.cartRepository.save(otherCart);
            }
            Optional<Product> product = productRepository.findById(reqAddItemToCart.getProductId());
            if(product.isPresent()){
                Product realProduct = product.get();
                CartItem oldCartItem = this.cartItemRepository.findByCartAndProduct(cart, realProduct);
                if(oldCartItem ==null){
                    CartItem cartItem = new CartItem();
                    cartItem.setCart(cart);
                    cartItem.setProduct(realProduct);
                    cartItem.setQuantity(reqAddItemToCart.getQuantity());
                    cartItem.setPrice(realProduct.getPrice() * reqAddItemToCart.getQuantity());
                    this.cartItemRepository.save(cartItem);
                    cart.setCount(cart.getCount() + 1);
                    cart.setSumPrice(cart.getSumPrice() + cartItem.getPrice());
                    cart.getCartItems().add(cartItem);
                }else{
                    oldCartItem.setQuantity(oldCartItem.getQuantity() + reqAddItemToCart.getQuantity());
                    oldCartItem.setPrice(oldCartItem.getProduct().getPrice() * oldCartItem.getQuantity());
                    this.cartItemRepository.save(oldCartItem);
                    cart.setSumPrice(cart.getSumPrice() + oldCartItem.getProduct().getPrice() * reqAddItemToCart.getQuantity());
                }
            }
            cart = this.cartRepository.save(cart);
            return cart;
    }


    public Cart updateQuantityItemInCart(ReqUpdateToCart reqUpdateToCart) throws AppException {
        Optional<Cart> cart = this.cartRepository.findById(reqUpdateToCart.getCartId());
        if(cart.isPresent()){
            Cart realCart = cart.get();
           CartItem cartItem = realCart.getCartItems().stream().filter(item -> item.getId() == reqUpdateToCart.getCartItemId()).findFirst().orElse(null);
              if(cartItem != null){
                cartItem.setQuantity(reqUpdateToCart.getQuantity());
                cartItem.setPrice(cartItem.getProduct().getPrice() * cartItem.getQuantity());
                this.cartItemRepository.save(cartItem);
                realCart.setSumPrice(realCart.getCartItems().stream().mapToDouble(CartItem::getPrice).sum());
                this.cartRepository.save(realCart);
              }
            return cart.get();
        }else {
            throw new AppException("Cart not found");
        }
    }

    public Cart deleteItemInCart(long cartItemId) throws AppException {
        Optional<CartItem> cartItem = this.cartItemRepository.findById(cartItemId);
        if(cartItem.isPresent()){
            CartItem realCartItem = cartItem.get();
            Cart cart = realCartItem.getCart();
            cart.getCartItems().remove(realCartItem);
            this.cartItemRepository.delete(realCartItem);
            cart.setSumPrice(cart.getCartItems().stream().mapToDouble(CartItem::getPrice).sum());
            cart.setCount(cart.getCartItems().size());
            this.cartRepository.save(cart);
            return cart;
        }
        throw new AppException("Cart item not found");
    }

    public Cart getCartByCustomerId(long customerId) throws AppException {
        Optional<Customer> customerOptional = customerRepository.findById(customerId);
        if(customerOptional.isEmpty()){
            throw new AppException("Customer not found");
        }
        Customer customer = customerOptional.get();
        Cart cart = this.cartRepository.findByCustomer(customer);
        if(cart == null){
            throw new AppException("Cart not found");
        }
        return cart;
    }
}
