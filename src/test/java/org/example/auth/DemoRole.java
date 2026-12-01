package org.example.auth;

public enum DemoRole {
    REPRESENTATIVE("user1", "Представитель пользователя"),
    MODERATOR("product_moderator", "Модератор торговой площадки"),
    SUPER_MODERATOR("product_supermoderator", "Супермодератор торговой площадки");

    public final String login;
    public final String title;

    DemoRole(String login, String title) {
        this.login = login;
        this.title = title;
    }

    @Override public String toString() { return title; }
}
