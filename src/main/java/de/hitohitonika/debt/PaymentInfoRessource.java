package de.hitohitonika.debt;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestResponse;

import java.math.BigDecimal;
import java.util.List;

/**
 * Concrete return types + fixed media type let Quarkus pick the writer and
 * generate reflection-free Jackson serializers at build time.
 */
@Path("/paymentinfo")
@GateProtected
@Produces(MediaType.APPLICATION_JSON)
public class PaymentInfoRessource {
    private final PaymentInfoService paymentInfoService;

    public PaymentInfoRessource(PaymentInfoService paymentInfoService) {
        this.paymentInfoService = paymentInfoService;
    }

    @GET
    public List<PaymentInfo> getPaymentInfos() {
        return paymentInfoService.getAllPaymentInfos();
    }

    @GET
    @Path("/user")
    public RestResponse<PaymentInfo> getPaymentInfoByName(@QueryParam("name") String name) {
        if (name == null || name.isEmpty()) {
            return RestResponse.status(RestResponse.Status.BAD_REQUEST);
        }

        return PaymentInfo.<PaymentInfo>find("name", name).firstResultOptional()
                .map(RestResponse::ok)
                .orElseGet(() -> RestResponse.status(RestResponse.Status.NOT_FOUND));
    }

    @POST
    @Path("/pay")
    public RestResponse<PaymentInfo> payDebt(@QueryParam("name") String name, @QueryParam("amount") BigDecimal amount) {
        if (name == null || amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return RestResponse.status(RestResponse.Status.BAD_REQUEST);
        }

        var info = this.paymentInfoService.payDebt(name, amount);

        if (info == null) {
            return RestResponse.status(RestResponse.Status.NOT_FOUND);
        }

        return RestResponse.ok(info);
    }

    @PUT
    @Path("/user")
    public RestResponse<PaymentInfo> updatePaymentInfo(@QueryParam("name") String name) {
        if (name == null || name.isEmpty()) {
            return RestResponse.status(RestResponse.Status.BAD_REQUEST);
        }

        try {
            return RestResponse.ok(paymentInfoService.addUser(name));
        } catch (IllegalStateException e) {
            return RestResponse.status(Response.Status.UNAVAILABLE_FOR_LEGAL_REASONS);
        }
    }
}
