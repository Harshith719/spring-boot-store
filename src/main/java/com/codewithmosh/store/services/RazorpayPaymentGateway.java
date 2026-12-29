package com.codewithmosh.store.services;

import com.codewithmosh.store.config.RazorpayConfig;
import com.codewithmosh.store.dtos.PaymentResult;
import com.codewithmosh.store.dtos.PaymentSession;
import com.codewithmosh.store.entities.Order;
import com.codewithmosh.store.entities.PaymentStatus;
import com.codewithmosh.store.exceptions.PaymentException;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RazorpayPaymentGateway implements PaymentGateway {

    private static final String CURRENCY = "INR";

    private final RazorpayConfig razorpayConfig;

    /**
     * @param order
     * @return
     */
    @Override
    public PaymentSession checkout(Order order) {

        try {
            RazorpayClient razorpay = new RazorpayClient(razorpayConfig.getKeyId(), razorpayConfig.getKeySecret());
            JSONObject orderRequest = new JSONObject();
            long amount = order.getTotalPrice().setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
            orderRequest.put("amount", amount); // Amount is in currency subunits.
            orderRequest.put("currency",CURRENCY);
            orderRequest.put("receipt", "order_" + order.getId());

            String razorpayOrderId = razorpay.orders.create(orderRequest).get("id").toString();
            System.out.println("Order placed successfully with payment order id " + razorpayOrderId);

            return new PaymentSession(
                    razorpayOrderId,
                    amount,
                    CURRENCY,
                    Map.of("keyId", razorpayConfig.getKeyId())
            );
        } catch (RazorpayException e) {
            throw new PaymentException("Could not create the payment order", e);
        }
    }

    /**
     * @param payload
     * @param signature
     * @return
     *
     * server side verification callback
     */
    @Override
    public PaymentResult parseWebhook(String payload, String signature){
        try {

            boolean valid = Utils.verifyWebhookSignature(payload, signature, razorpayConfig.getWebhookSecret());
            if(!valid){
                throw new BadCredentialsException("Bad credentials");
            }
            JSONObject webhookDto = null;
            try {
                webhookDto = new JSONObject(payload);
            } catch (JSONException e) {
                throw new PaymentException("Incorrect JSON payload");
            }
            String event = webhookDto.optString("event", "");
            String razorpayOrderId = webhookDto.getJSONObject("payload").getJSONObject("payment").getJSONObject("entity").optString("order_id", null);
            if (razorpayOrderId == null) {
                return null;
            }
            if(event.equals("order.paid")) {
                return new PaymentResult(PaymentStatus.PAID, razorpayOrderId);
            }else if(event.equals("payment.failed")) {
                JSONObject paymentEntity = webhookDto.getJSONObject("payload").getJSONObject("payment").getJSONObject("entity");
                System.out.println("payment failed for Order " + paymentEntity.getString("order_id") + " paymentId " + paymentEntity.getString("id"));
                return new PaymentResult(PaymentStatus.FAILED, razorpayOrderId);
            }
        } catch (RazorpayException e) {
            throw new PaymentException("Could not verify the webhook signature");
        }
        return null;
    }

    /**
     * @param providerOrderId
     * @param paymentId
     * @param signature
     * @return
     *
     * browser side verification callback
     */
    @Override
    public boolean verify(String providerOrderId, String paymentId, String signature) {

        JSONObject options = new JSONObject();
        options.put("razorpay_order_id", providerOrderId);
        options.put("razorpay_payment_id", paymentId);
        options.put("razorpay_signature", signature);

        boolean status = false;
        try {
            status = Utils.verifyPaymentSignature(options, razorpayConfig.getKeySecret());
        } catch (RazorpayException e) {
            System.out.println(e);
            throw new PaymentException(e);
        }
        return status;
    }
}
