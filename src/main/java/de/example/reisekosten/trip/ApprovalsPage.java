package de.example.reisekosten.trip;

import dev.meak.ModelData;
import dev.meak.Page;
import dev.meak.Roles;
import dev.meak.UserId;

@Page("/genehmigungen.html")
@Roles("MANAGER")
class ApprovalsPage {

    @ModelData("user")
    String user(@UserId String userId) {
        return userId;
    }
}
