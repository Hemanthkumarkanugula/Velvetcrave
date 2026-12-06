<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,com.velvetcrave.KitchenServlet.Dish,com.velvetcrave.KitchenServlet.Line" %>
<%!
@SuppressWarnings("unchecked")
private <T> List<T> items(Object value) {
    return (List<T>) value;
}
%>
<%
String base = request.getContextPath();
String token = (String) request.getAttribute("token");
List<Dish> menu = items(request.getAttribute("menu"));
List<Line> lines = items(request.getAttribute("lines"));
%>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>VelvetCrave · Indian Kitchen</title>
    <link rel="stylesheet" href="<%= base %>/assets/style.css">
</head>
<body>
<header class="top">
    <a class="brand" href="<%= base %>/menu">Velvet<em>Crave</em></a>
    <nav aria-label="Main navigation"><a href="#menu">Menu</a><a class="bag-link" href="#bag">Bag (<%= request.getAttribute("count") %>)</a></nav>
</header>
<main>
    <section class="hero" aria-labelledby="hero-title">
        <div class="hero-copy">
            <p class="eyebrow">INDIAN KITCHEN</p>
            <h1 id="hero-title">From the fire.<br><em>To your table.</em></h1>
            <p>Slow-cooked biryani, tandoor classics and something sweet to finish.</p>
            <a class="button" href="#menu">Explore the menu</a>
        </div>
    </section>
    <div class="layout">
        <section id="menu" aria-labelledby="menu-title">
            <h2 id="menu-title">The menu</h2>
            <div class="tiles">
                <% for (Dish dish : menu) { %>
                <article class="tile">
                    <p class="eyebrow"><%= dish.category() %></p>
                    <h3><%= dish.name() %></h3>
                    <p><%= dish.description() %></p>
                    <div class="price">
                        <strong>₹<%= dish.price() %></strong>
                        <form method="post" action="<%= base %>/menu">
                            <input type="hidden" name="token" value="<%= token %>">
                            <input type="hidden" name="dish" value="<%= dish.id() %>">
                            <button name="action" value="add" aria-label="Add <%= dish.name() %>">+ Add</button>
                        </form>
                    </div>
                </article>
                <% } %>
            </div>
        </section>
        <aside class="bag" id="bag" aria-labelledby="bag-title">
            <h2 id="bag-title">Your bag</h2>
            <% if (request.getAttribute("confirmation") != null) { %>
                <p class="confirmation" role="status"><%= request.getAttribute("confirmation") %></p>
            <% } %>
            <% if (lines.isEmpty()) { %>
                <p>Your bag is empty.</p>
            <% } else { %>
                <% for (Line line : lines) { %>
                    <div class="line">
                        <div><strong><%= line.dish().name() %></strong><br><small>Qty <%= line.quantity() %> · ₹<%= line.subtotal() %></small></div>
                        <form method="post" action="<%= base %>/menu">
                            <input type="hidden" name="token" value="<%= token %>">
                            <input type="hidden" name="dish" value="<%= line.dish().id() %>">
                            <button name="action" value="remove" aria-label="Remove one <%= line.dish().name() %>">−</button>
                        </form>
                    </div>
                <% } %>
                <div class="price total"><strong>Total</strong><strong>₹<%= request.getAttribute("total") %></strong></div>
                <form method="post" action="<%= base %>/menu">
                    <input type="hidden" name="token" value="<%= token %>">
                    <button class="button" name="action" value="order">Place demo order</button>
                </form>
            <% } %>
        </aside>
    </div>
</main>
</body>
</html>
