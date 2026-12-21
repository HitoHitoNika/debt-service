package de.hitohitonika.debt;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.hibernate.jpa.HibernateHints;

import java.util.List;

@Path("/debts")
public class DebtView {
    private final static List<String> CAT_MEDIA_LINKS = List.of(
            "https://media1.tenor.com/m/v7KCJld0oo0AAAAC/choy-cat.gif",
            "https://media1.tenor.com/m/ktQmSQl3GvoAAAAd/kataman-cat.gif",
            "https://media1.tenor.com/m/KfPoZmalV00AAAAd/cuh-cuh-cat.gif",
            "https://media1.tenor.com/m/tmK6vWeDw6AAAAAd/catsena.gif",
            "https://media1.tenor.com/m/LZjUkhWST2cAAAAd/4evil-jabroni-mike.gif",
            "https://media1.tenor.com/m/v7KCJld0oo0AAAAC/choy-cat.gif",
            "https://media1.tenor.com/m/o_5RQarGvJ0AAAAd/kiss.gif",
            "https://media1.tenor.com/m/F-XdiaIlslsAAAAd/orange-cat.gif",
            "https://media1.tenor.com/m/eEImeJOo-58AAAAd/cat-laughing-meme.gif",
            "https://media1.tenor.com/m/i6HUfyNrvNYAAAAd/larry-larry-cat.gif",
            "https://media1.tenor.com/m/zaulJgJ3xPQAAAAd/cat-flash.gif",
            "https://media1.tenor.com/m/v7KCJld0oo0AAAAC/choy-cat.gif",
            "https://media1.tenor.com/m/BuImo5Z739UAAAAd/cat.gif",
            "https://media1.tenor.com/m/yL-hnD0X5eIAAAAd/buh.gif",
            "https://media1.tenor.com/m/zGQLL-kwwEoAAAAd/cat-meme-pee.gif",
            "https://media1.tenor.com/m/TV_GLJrCn2oAAAAd/uuh-cat.gif",
            "https://media1.tenor.com/m/v7KCJld0oo0AAAAC/choy-cat.gif",
            "https://media1.tenor.com/m/oCqm_-5NBaEAAAAd/aa-uh-uh-uh.gif",
            "https://media1.tenor.com/m/gmYV0hxLe6YAAAAC/kedinehir-nehirkedi.gif",
            "https://media1.tenor.com/m/huz2P7A-GtsAAAAC/cat-oi.gif",
            "https://media1.tenor.com/m/v7KCJld0oo0AAAAC/choy-cat.gif"
    );

    /**
     * Type-safe templates: Qute validates all expressions at build time and generates
     * value resolvers for PaymentInfo, so no reflection is needed in the native image.
     * basePath = "" keeps the template at templates/debts.html.
     */
    @CheckedTemplate(basePath = "")
    static class Templates {
        static native TemplateInstance debts(List<PaymentInfo> payments,
                                             List<String> userNames,
                                             String selectedName,
                                             List<String> catLinks);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getDebtsOverview(@QueryParam("name") String nameToFilter) {
        // Read-only: Hibernate keeps no snapshots for dirty checking
        List<PaymentInfo> allPayments = PaymentInfo.<PaymentInfo>find("order by name")
                .withHint(HibernateHints.HINT_READ_ONLY, true)
                .list();

        // Names are unique (DB constraint), so no distinct() needed
        List<String> userNames = allPayments.stream()
                .map(info -> info.name)
                .toList();

        List<PaymentInfo> filteredPayments = allPayments;

        if (nameToFilter != null && !nameToFilter.isBlank() && userNames.contains(nameToFilter)) {
            filteredPayments = allPayments.stream()
                    .filter(info -> info.name.equals(nameToFilter))
                    .toList();
        }

        return Templates.debts(filteredPayments, userNames, nameToFilter, CAT_MEDIA_LINKS);
    }
}
