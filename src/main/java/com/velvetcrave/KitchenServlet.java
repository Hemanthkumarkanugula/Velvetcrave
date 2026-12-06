package com.velvetcrave;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@WebServlet(urlPatterns = {"/menu", "/health"})
public class KitchenServlet extends HttpServlet {
    public record Dish(String id, String category, String name, String description, int price) {}
    public record Line(Dish dish, int quantity) {
        public int subtotal() {
            return dish.price() * quantity;
        }
    }

    private static final List<Dish> MENU = List.of(
        new Dish("biryani", "DUM COOKED", "Hyderabadi Dum Biryani", "Saffron basmati, slow-cooked chicken and crispy onions.", 349),
        new Dish("paneer", "VEGETARIAN", "Charcoal Paneer Tikka", "Smoky paneer, bell peppers and mint chutney.", 279),
        new Dish("dal", "VEGETARIAN", "Black Dal Makhani", "Slow-cooked black lentils finished with butter and cream.", 249),
        new Dish("kebab", "FROM THE TANDOOR", "Malai Chicken Kebab", "Cream-marinated chicken with charred lemon.", 319),
        new Dish("naan", "BREAD", "Garlic Butter Naan", "Tandoor-baked naan with roasted garlic and coriander.", 79),
        new Dish("shahi", "DESSERT", "Shahi Tukda", "Crisp brioche, cardamom rabri and pistachios.", 159)
    );

    private static final class Cart {
        final String token = UUID.randomUUID().toString();
        final Map<Dish, Integer> quantities = new LinkedHashMap<>();
        String confirmation;
    }

    private Cart cart(HttpSession session) {
        synchronized (session) {
            Cart cart = (Cart) session.getAttribute("cart");
            if (cart == null) {
                cart = new Cart();
                session.setAttribute("cart", cart);
            }
            return cart;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if ("/health".equals(request.getServletPath())) {
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().println("OK");
            return;
        }

        response.setHeader("Cache-Control", "no-store");
        Cart cart = cart(request.getSession());
        synchronized (cart) {
            List<Line> lines = cart.quantities.entrySet().stream()
                .map(entry -> new Line(entry.getKey(), entry.getValue())).toList();
            request.setAttribute("lines", lines);
            request.setAttribute("total", lines.stream().mapToInt(Line::subtotal).sum());
            request.setAttribute("count", lines.stream().mapToInt(Line::quantity).sum());
            request.setAttribute("confirmation", cart.confirmation);
            cart.confirmation = null;
        }
        request.setAttribute("token", cart.token);
        request.setAttribute("menu", MENU);
        request.getRequestDispatcher("/WEB-INF/menu.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!"/menu".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        Cart cart = cart(request.getSession());
        if (!cart.token.equals(request.getParameter("token"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String action = request.getParameter("action");
        if ("order".equals(action)) {
            synchronized (cart) {
                if (!cart.quantities.isEmpty()) {
                    cart.confirmation = "Demo order placed for ₹"
                        + cart.quantities.entrySet().stream()
                            .mapToInt(entry -> entry.getKey().price() * entry.getValue()).sum()
                        + ".";
                    cart.quantities.clear();
                }
            }
        } else if ("add".equals(action) || "remove".equals(action)) {
            Dish dish = MENU.stream().filter(item -> item.id().equals(request.getParameter("dish")))
                .findFirst().orElse(null);
            if (dish == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            synchronized (cart) {
                int quantity = cart.quantities.getOrDefault(dish, 0) + ("add".equals(action) ? 1 : -1);
                if (quantity <= 0) {
                    cart.quantities.remove(dish);
                } else {
                    cart.quantities.put(dish, Math.min(quantity, 20));
                }
            }
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader("Location", request.getContextPath() + "/menu#bag");
    }
}
