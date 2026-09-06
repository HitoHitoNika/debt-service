package de.hitohitonika.debt;

import de.hitohitonika.debt.db.PaymentInfo;
import de.hitohitonika.debt.db.PaymentInfoService;
import io.smallrye.common.constraint.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;

@Path("/paymentinfo")
public class PaymentInfoRessource {
    private final PaymentInfoService paymentInfoService;

    public PaymentInfoRessource(PaymentInfoService paymentInfoService) {
        this.paymentInfoService = paymentInfoService;
    }

    @GET
    public Response getPaymentInfos() {
        return Response.ok(paymentInfoService.getAllPaymentInfos()).build();
    }

    @GET
    @Path("/user")
    public Response getPaymentInfoByName(@QueryParam("name") String name) {
        if (name == null || name.isEmpty()) {
            return  Response.status(Response.Status.BAD_REQUEST).build();
        }

        var info = PaymentInfo.find("name", name).firstResultOptional();
        return info.map(Response::ok)
                .orElseGet(
                        () -> Response.status(Response.Status.NOT_FOUND)
                ).build();
    }

    @POST
    @Path("/pay")
    public Response payDebt(@QueryParam("name") String name, @QueryParam("amount") BigDecimal amount) {
        if(name == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        var info = this.paymentInfoService.payDebt(name, amount);

        if (info == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(info).build();
    }

    @PUT
    @Path("/user")
    public Response updatePaymentInfo(@QueryParam("name") String name) {
        if(name == null || name.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        try {
            var newInfo = paymentInfoService.addUser(name);
            return Response.ok(newInfo).build();
        } catch (IllegalStateException e) {
            return Response.status(Response.Status.UNAVAILABLE_FOR_LEGAL_REASONS).build();
        }
    }
}
