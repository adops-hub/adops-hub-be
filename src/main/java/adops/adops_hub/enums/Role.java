package adops.adops_hub.enums;

public enum Role {

    ADMIN(true, true),
    MANAGER(true, false),
    VIEWER(false, false);

    private final boolean approvesActions;
    private final boolean managesUsers;

    Role(boolean approvesActions, boolean managesUsers) {
        this.approvesActions = approvesActions;
        this.managesUsers = managesUsers;
    }

    public boolean canApproveActions() {
        return approvesActions;
    }

    public boolean canManageUsers() {
        return managesUsers;
    }
}