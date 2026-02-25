<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Shopping Cart - ShopEase</title>
</head>
<body>
    <div th:fragment="content">
        <h2 class="text-white mb-4"><i class="fas fa-shopping-cart me-2"></i>Shopping Cart</h2>
        
        <div th:if="${message}" class="alert alert-success alert-dismissible fade show" role="alert">
            <i class="fas fa-check-circle me-2"></i> <span th:text="${message}"></span>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        
        <div th:if="${error}" class="alert alert-danger alert-dismissible fade show" role="alert">
            <i class="fas fa-exclamation-circle me-2"></i> <span th:text="${error}"></span>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        
        <div th:if="${cartItems == null or cartItems.isEmpty()}" class="card p-5 text-center">
            <i class="fas fa-shopping-cart fa-4x text-muted mb-3"></i>
            <h4>Your cart is empty</h4>
            <p class="text-muted">Looks like you haven't added any items to your cart yet.</p>
            <a href="/products" class="btn btn-primary mx-auto" style="width:200px;">Continue Shopping</a>
        </div>
        
        <div th:unless="${cartItems == null or cartItems.isEmpty()}">
            <div class="row">
                <div class="col-md-8">
                    <div class="card mb-3" th:each="item : ${cartItems}">
                        <div class="card-body">
                            <div class="row align-items-center">
                                <div class="col-md-2">
                                    <img th:src="${item.product.imageUrl}" th:alt="${item.product.name}" 
                                         class="img-fluid rounded" style="max-height:80px; width:auto;">
                                </div>
                                <div class="col-md-4">
                                    <h5 th:text="${item.product.name}">Product Name</h5>
                                    <p class="text-muted small" th:text="${item.product.brand}">Brand</p>
                                </div>
                                <div class="col-md-2">
                                    <form th:action="@{/cart/update/{id}(id=${item.id})}" method="post">
                                        <input type="number" name="quantity" class="form-control" 
                                               th:value="${item.quantity}" min="1" style="width:80px;">
                                    </form>
                                </div>
                                <div class="col-md-2">
                                    <p class="fw-bold mb-0" th:text="'$' + ${item.product.price}">$0.00</p>
                                    <p class="text-muted small" th:text="'Subtotal: $' + ${item.product.price * item.quantity}"></p>
                                </div>
                                <div class="col-md-2">
                                    <form th:action="@{/cart/remove/{id}(id=${item.id})}" method="post">
                                        <button type="submit" class="btn btn-sm btn-danger">
                                            <i class="fas fa-trash me-1"></i>Remove
                                        </button>
                                    </form>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                
                <div class="col-md-4">
                    <div class="card">
                        <div class="card-body">
                            <h5 class="card-title">Order Summary</h5>
                            <hr>
                            <div class="d-flex justify-content-between mb-2">
                                <span>Subtotal:</span>
                                <span th:text="'$' + ${total}">$0.00</span>
                            </div>
                            <div class="d-flex justify-content-between mb-2">
                                <span>Shipping:</span>
                                <span>$10.00</span>
                            </div>
                            <hr>
                            <div class="d-flex justify-content-between mb-3">
                                <strong>Total:</strong>
                                <strong th:text="'$' + ${total + 10}">$0.00</strong>
                            </div>
                            <a href="/checkout" class="btn btn-primary w-100">Proceed to Checkout</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    
    <script>
        // Auto-submit quantity changes
        document.querySelectorAll('input[name="quantity"]').forEach(input => {
            input.addEventListener('change', function() {
                this.form.submit();
            });
        });
    </script>
</body>
</html>


<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Checkout - ShopEase</title>
</head>
<body>
    <div th:fragment="content">
        <div class="row">
            <div class="col-12">
                <h2 class="text-white mb-4"><i class="fas fa-credit-card me-2"></i>Checkout</h2>
            </div>
        </div>
        
        <div th:if="${cartItems == null or cartItems.isEmpty()}" class="alert alert-warning">
            Your cart is empty. <a href="/products">Continue shopping</a>
        </div>
        
        <div th:unless="${cartItems == null or cartItems.isEmpty()}" class="row">
            <!-- Order Summary -->
            <div class="col-md-7">
                <div class="card mb-4">
                    <div class="card-header bg-primary text-white">
                        <h5 class="mb-0">Order Summary</h5>
                    </div>
                    <div class="card-body">
                        <div class="table-responsive">
                            <table class="table">
                                <thead>
                                    <tr>
                                        <th>Product</th>
                                        <th>Price</th>
                                        <th>Quantity</th>
                                        <th>Subtotal</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr th:each="item : ${cartItems}">
                                        <td>
                                            <div class="d-flex align-items-center">
                                                <img th:src="${item.product.imageUrl}" th:alt="${item.product.name}" 
                                                     style="width: 50px; height: 50px; object-fit: contain; margin-right: 10px;">
                                                <span th:text="${item.product.name}">Product</span>
                                            </div>
                                        </td>
                                        <td th:text="'$' + ${item.product.price}">$0.00</td>
                                        <td th:text="${item.quantity}">1</td>
                                        <td th:text="'$' + ${item.product.price * item.quantity}">$0.00</td>
                                    </tr>
                                </tbody>
                                <tfoot>
                                    <tr>
                                        <th colspan="3" class="text-end">Subtotal:</th>
                                        <th th:text="'$' + ${total}">$0.00</th>
                                    </tr>
                                    <tr>
                                        <th colspan="3" class="text-end">Shipping:</th>
                                        <th>$10.00</th>
                                    </tr>
                                    <tr>
                                        <th colspan="3" class="text-end">Total:</th>
                                        <th class="text-primary" th:text="'$' + ${total + 10}">$0.00</th>
                                    </tr>
                                </tfoot>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
            
            <!-- Shipping & Payment -->
            <div class="col-md-5">
                <div class="card mb-4">
                    <div class="card-header bg-primary text-white">
                        <h5 class="mb-0">Shipping Information</h5>
                    </div>
                    <div class="card-body">
                        <form th:action="@{/checkout/process}" method="post">
                            <div class="mb-3">
                                <label for="fullName" class="form-label">Full Name</label>
                                <input type="text" class="form-control" id="fullName" name="fullName" 
                                       th:value="${user != null ? user.name : ''}" required>
                            </div>
                            
                            <div class="mb-3">
                                <label for="email" class="form-label">Email</label>
                                <input type="email" class="form-control" id="email" name="email" 
                                       th:value="${user != null ? user.email : ''}" readonly>
                            </div>
                            
                            <div class="mb-3">
                                <label for="phone" class="form-label">Phone Number</label>
                                <input type="tel" class="form-control" id="phone" name="phone" 
                                       th:value="${user != null ? user.phone : ''}" required>
                            </div>
                            
                            <div class="mb-3">
                                <label for="address" class="form-label">Shipping Address</label>
                                <textarea class="form-control" id="address" name="shippingAddress" rows="3" 
                                          th:text="${user != null ? user.address : ''}" required></textarea>
                            </div>
                            
                            <div class="mb-3">
                                <label for="paymentMethod" class="form-label">Payment Method</label>
                                <select class="form-select" id="paymentMethod" name="paymentMethod" required>
                                    <option value="">Select payment method</option>
                                    <option value="Credit Card">Credit Card</option>
                                    <option value="Debit Card">Debit Card</option>
                                    <option value="PayPal">PayPal</option>
                                    <option value="Cash on Delivery">Cash on Delivery</option>
                                </select>
                            </div>
                            
                            <hr>
                            
                            <div class="d-grid gap-2">
                                <button type="submit" class="btn btn-success btn-lg">
                                    <i class="fas fa-check-circle me-2"></i>Place Order
                                </button>
                                <a href="/cart" class="btn btn-outline-secondary">
                                    <i class="fas fa-arrow-left me-2"></i>Back to Cart
                                </a>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>

<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>ShopEase - Home</title>
</head>
<body>
    <div th:fragment="content">
        <!-- Hero Section -->
        <div class="row align-items-center mb-5">
            <div class="col-lg-6">
                <h1 class="display-4 fw-bold text-white">Welcome to ShopEase!</h1>
                <p class="lead text-white-50">Discover amazing products at unbeatable prices. Shop with confidence and enjoy exclusive deals.</p>
                <a href="/products" class="btn btn-primary btn-lg me-2">
                    <i class="fas fa-shopping-bag me-2"></i>Shop Now
                </a>
            </div>
            <div class="col-lg-6">
                <img src="https://images.unsplash.com/photo-1607083206866-6c852e3d2ed2?w=600" alt="Shopping" class="img-fluid rounded-3 shadow">
            </div>
        </div>

        <!-- Categories -->
        <div class="row mb-5">
            <div class="col-12">
                <h2 class="text-white mb-4"><i class="fas fa-tags me-2"></i>Shop by Category</h2>
            </div>
            <div class="col-md-3 mb-3" th:each="category : ${categories}">
                <div class="card text-center p-4">
                    <i class="fas fa-box category-icon"></i>
                    <h5 th:text="${category}">Category</h5>
                    <a th:href="@{/products(category=${category})}" class="btn btn-outline-primary mt-2">Browse</a>
                </div>
            </div>
        </div>

        <!-- New Arrivals -->
        <div class="row">
            <div class="col-12">
                <h2 class="text-white mb-4"><i class="fas fa-fire me-2"></i>New Arrivals</h2>
            </div>
            <div class="col-md-4 mb-4" th:each="product : ${newArrivals}" th:if="${newArrivals != null}">
                <div class="card product-card">
                    <img th:src="${product.imageUrl}" class="card-img-top" th:alt="${product.name}">
                    <div class="card-body">
                        <h5 class="card-title" th:text="${product.name}">Product</h5>
                        <p class="text-muted small" th:text="${product.category}">Category</p>
                        <div class="d-flex justify-content-between align-items-center">
                            <span class="price" th:text="'$' + ${product.price}">$99.99</span>
                            <a th:href="@{/product/{id}(id=${product.id})}" class="btn btn-primary btn-sm">
                                <i class="fas fa-eye me-1"></i>View
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>

<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org" xmlns:sec="http://www.thymeleaf.org/thymeleaf-extras-springsecurity5">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title th:text="${title} ?: 'ShopEase - Your Shopping Destination'">ShopEase</title>
    
    <!-- Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Font Awesome -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    
    <style>
        :root {
            --primary-gradient: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            --primary-color: #4e54c8;
            --secondary-color: #8f94fb;
            --accent-color: #ff6b6b;
        }
        
        body {
            background: var(--primary-gradient);
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            min-height: 100vh;
            margin: 0;
            padding: 0;
        }
        
        /* Navbar */
        .navbar {
            background: linear-gradient(135deg, #4e54c8, #8f94fb) !important;
            box-shadow: 0 4px 15px rgba(0,0,0,0.2);
            padding: 1rem 0;
        }
        
        .navbar-brand {
            font-size: 1.8rem;
            font-weight: bold;
            color: white !important;
            text-shadow: 2px 2px 4px rgba(0,0,0,0.2);
        }
        
        .navbar-brand i {
            color: #ff6b6b;
            margin-right: 10px;
        }
        
        .nav-link {
            color: white !important;
            font-weight: 500;
            margin: 0 10px;
            transition: all 0.3s;
        }
        
        .nav-link:hover {
            color: #ff6b6b !important;
            transform: translateY(-2px);
        }
        
        /* Search Box */
        .search-box {
            background: rgba(255,255,255,0.2);
            border-radius: 30px;
            padding: 5px;
        }
        
        .search-box input {
            border: none;
            background: transparent;
            color: white;
            padding: 10px 20px;
            width: 250px;
        }
        
        .search-box input::placeholder {
            color: rgba(255,255,255,0.7);
        }
        
        .search-box input:focus {
            outline: none;
        }
        
        .search-box button {
            border-radius: 30px;
            padding: 10px 25px;
            background: white;
            border: none;
            color: #4e54c8;
            font-weight: 600;
        }
        
        .search-box button:hover {
            background: #ff6b6b;
            color: white;
        }
        
        /* Cards */
        .card {
            border: none;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.1);
            transition: all 0.3s;
            background: rgba(255,255,255,0.95);
            backdrop-filter: blur(10px);
            margin-bottom: 20px;
            overflow: hidden;
        }
        
        .card:hover {
            transform: translateY(-10px);
            box-shadow: 0 20px 40px rgba(0,0,0,0.2);
        }
        
        .product-card {
            height: 100%;
        }
        
        .product-card img {
            height: 200px;
            width: 100%;
            object-fit: cover;
            transition: transform 0.5s;
        }
        
        .product-card:hover img {
            transform: scale(1.1);
        }
        
        .card-body {
            padding: 1.5rem;
        }
        
        /* Buttons */
        .btn-primary {
            background: linear-gradient(135deg, #4e54c8, #8f94fb);
            border: none;
            padding: 10px 30px;
            border-radius: 25px;
            font-weight: 600;
            transition: all 0.3s;
            color: white;
        }
        
        .btn-primary:hover {
            transform: scale(1.05);
            box-shadow: 0 5px 15px rgba(78,84,200,0.4);
        }
        
        .btn-outline-primary {
            border: 2px solid #4e54c8;
            color: #4e54c8;
            border-radius: 25px;
            padding: 8px 25px;
            font-weight: 600;
            transition: all 0.3s;
            background: transparent;
        }
        
        .btn-outline-primary:hover {
            background: linear-gradient(135deg, #4e54c8, #8f94fb);
            border-color: transparent;
            color: white;
        }
        
        /* Price */
        .price {
            font-size: 1.5rem;
            font-weight: bold;
            color: #4e54c8;
        }
        
        /* Footer */
        .footer {
            background: linear-gradient(135deg, #4e54c8, #8f94fb);
            color: white;
            padding: 2rem 0;
            margin-top: 3rem;
        }
        
        .footer a {
            color: white;
            text-decoration: none;
            transition: color 0.3s;
        }
        
        .footer a:hover {
            color: #ff6b6b;
        }
        
        .footer h5 i {
            color: #ff6b6b;
            margin-right: 10px;
        }
        
        /* Alerts */
        .alert {
            border-radius: 10px;
            border: none;
            animation: slideIn 0.5s ease;
        }
        
        @keyframes slideIn {
            from {
                transform: translateY(-20px);
                opacity: 0;
            }
            to {
                transform: translateY(0);
                opacity: 1;
            }
        }
        
        /* Text Colors */
        .text-white {
            color: white !important;
        }
        
        .text-white-50 {
            color: rgba(255,255,255,0.8) !important;
        }
        
        /* Category Icons */
        .category-icon {
            font-size: 3rem;
            color: #4e54c8;
            margin-bottom: 1rem;
        }
        
        /* Cart Badge */
        .cart-badge {
            position: absolute;
            top: -8px;
            right: -8px;
            background: #ff6b6b;
            color: white;
            border-radius: 50%;
            padding: 2px 6px;
            font-size: 0.8rem;
        }
        
        /* Responsive */
        @media (max-width: 768px) {
            .search-box input {
                width: 150px;
            }
        }
    </style>
</head>
<body>
    <!-- Navigation -->
    <nav class="navbar navbar-expand-lg navbar-dark">
        <div class="container">
            <a class="navbar-brand" href="/">
                <i class="fas fa-shopping-cart"></i> ShopEase
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav me-auto">
                    <li class="nav-item">
                        <a class="nav-link" href="/"><i class="fas fa-home"></i> Home</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="/products"><i class="fas fa-box"></i> Products</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="/orders"><i class="fas fa-history"></i> My Orders</a>
                    </li>
                    <li class="nav-item position-relative">
                        <a class="nav-link" href="/cart">
                            <i class="fas fa-shopping-cart"></i> Cart
                            <span class="cart-badge" th:if="${cartCount != null and cartCount > 0}" th:text="${cartCount}">0</span>
                        </a>
                    </li>
                </ul>
                
                <form class="d-flex me-3 search-box" action="/search" method="get">
                    <input class="form-control me-2" type="search" name="keyword" placeholder="Search products...">
                    <button class="btn btn-light" type="submit"><i class="fas fa-search"></i></button>
                </form>
                
                <ul class="navbar-nav">
                    <li class="nav-item" sec:authorize="!isAuthenticated()">
                        <a class="nav-link" href="/login"><i class="fas fa-sign-in-alt"></i> Login</a>
                    </li>
                    <li class="nav-item" sec:authorize="!isAuthenticated()">
                        <a class="nav-link" href="/register"><i class="fas fa-user-plus"></i> Register</a>
                    </li>
                    <li class="nav-item" sec:authorize="isAuthenticated()">
                        <a class="nav-link" href="/profile"><i class="fas fa-user"></i> <span sec:authentication="name">User</span></a>
                    </li>
                    <li class="nav-item" sec:authorize="isAuthenticated()">
                        <a class="nav-link" href="/logout"><i class="fas fa-sign-out-alt"></i> Logout</a>
                    </li>
                </ul>
            </div>
        </div>
    </nav>

    <!-- Main Content -->
    <div class="container mt-4">
        <!-- Alert Messages -->
        <div th:if="${message}" class="alert alert-success alert-dismissible fade show" role="alert">
            <i class="fas fa-check-circle me-2"></i> <span th:text="${message}"></span>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <div th:if="${error}" class="alert alert-danger alert-dismissible fade show" role="alert">
            <i class="fas fa-exclamation-circle me-2"></i> <span th:text="${error}"></span>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        
        <!-- Page Content -->
        <div th:insert="${content}"></div>
    </div>

    <!-- Footer -->
    <footer class="footer">
        <div class="container">
            <div class="row">
                <div class="col-md-4">
                    <h5><i class="fas fa-shopping-cart"></i> ShopEase</h5>
                    <p>Your one-stop destination for all shopping needs. Quality products at best prices!</p>
                </div>
                <div class="col-md-4">
                    <h5>Quick Links</h5>
                    <ul class="list-unstyled">
                        <li><a href="/about">About Us</a></li>
                        <li><a href="/contact">Contact</a></li>
                        <li><a href="/faq">FAQ</a></li>
                    </ul>
                </div>
                <div class="col-md-4">
                    <h5>Follow Us</h5>
                    <a href="#" class="text-white me-3"><i class="fab fa-facebook fa-2x"></i></a>
                    <a href="#" class="text-white me-3"><i class="fab fa-twitter fa-2x"></i></a>
                    <a href="#" class="text-white"><i class="fab fa-instagram fa-2x"></i></a>
                </div>
            </div>
            <hr class="mt-4">
            <div class="text-center">
                <p>&copy; 2026 ShopEase. All rights reserved.</p>
            </div>
        </div>
    </footer>

    <!-- Scripts -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://code.jquery.com/jquery-3.7.0.min.js"></script>
    <script>
        // Auto-hide alerts after 5 seconds
        setTimeout(function() {
            $('.alert').fadeOut('slow');
        }, 5000);
    </script>
</body>
</html>

<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Order Confirmation - ShopEase</title>
</head>
<body>
    <div th:fragment="content">
        <div class="row justify-content-center">
            <div class="col-md-8">
                <div class="card p-4 text-center mb-4">
                    <div class="mb-4">
                        <i class="fas fa-check-circle text-success" style="font-size: 5rem;"></i>
                    </div>
                    <h2 class="mb-3">Thank You for Your Order!</h2>
                    <p class="lead" th:text="${message}">Your order has been placed successfully.</p>
                    
                    <div th:if="${order != null}" class="mt-4 text-start">
                        <hr>
                        <h4>Order Details</h4>
                        <p><strong>Order ID:</strong> #<span th:text="${order.id}"></span></p>
                        <p><strong>Order Date:</strong> <span th:text="${#temporals.format(order.orderDate, 'dd-MMM-yyyy HH:mm')}"></span></p>
                        <p><strong>Total Amount:</strong> $<span th:text="${order.totalAmount}"></span></p>
                        <p><strong>Payment Method:</strong> <span th:text="${order.paymentMethod}"></span></p>
                        <p><strong>Shipping Address:</strong> <span th:text="${order.shippingAddress}"></span></p>
                        
                        <h5 class="mt-3">Items Ordered:</h5>
                        <table class="table table-sm">
                            <thead>
                                <tr>
                                    <th>Product</th>
                                    <th>Qty</th>
                                    <th>Price</th>
                                    <th>Subtotal</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr th:each="item : ${order.orderItems}">
                                    <td th:text="${item.productName}">Product</td>
                                    <td th:text="${item.quantity}">1</td>
                                    <td th:text="'$' + ${item.price}">$0</td>
                                    <td th:text="'$' + ${item.price * item.quantity}">$0</td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                    
                    <hr>
                    <div class="mt-3">
                        <a href="/products" class="btn btn-primary me-2">Continue Shopping</a>
                        <a href="/orders" class="btn btn-outline-primary">View My Orders</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>


<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>My Orders - ShopEase</title>
</head>
<body>
    <div th:fragment="content">
        <h2 class="text-white mb-4"><i class="fas fa-box me-2"></i>My Orders</h2>
        
        <div th:if="${orders == null or orders.isEmpty()}" class="card p-5 text-center">
            <i class="fas fa-shopping-bag fa-4x text-muted mb-3"></i>
            <h4>No orders yet</h4>
            <p class="text-muted">You haven't placed any orders yet.</p>
            <a href="/products" class="btn btn-primary mx-auto" style="width:200px;">Start Shopping</a>
        </div>
        
        <div th:unless="${orders == null or orders.isEmpty()}" class="row">
            <div class="col-12">
                <div class="card mb-3" th:each="order : ${orders}">
                    <div class="card-header bg-primary text-white d-flex justify-content-between align-items-center">
                        <span>
                            <strong>Order #<span th:text="${order.id}"></span></strong>
                            <span class="ms-3" th:text="${#temporals.format(order.orderDate, 'dd-MMM-yyyy HH:mm')}"></span>
                        </span>
                        <span class="badge bg-light text-dark" th:text="${order.status}"></span>
                    </div>
                    <div class="card-body">
                        <div class="row">
                            <div class="col-md-8">
                                <h6>Items:</h6>
                                <div th:each="item : ${order.orderItems}" class="mb-2">
                                    <span th:text="${item.quantity} + 'x ' + ${item.productName}"></span>
                                    <span class="float-end" th:text="'$' + ${item.price * item.quantity}"></span>
                                </div>
                            </div>
                            <div class="col-md-4">
                                <p><strong>Total:</strong> $<span th:text="${order.totalAmount}"></span></p>
                                <p><strong>Payment:</strong> <span th:text="${order.paymentMethod}"></span></p>
                                <p><strong>Address:</strong> <span th:text="${order.shippingAddress}"></span></p>
                                <a th:href="@{/order-confirmation/{id}(id=${order.id})}" class="btn btn-sm btn-outline-primary">View Details</a>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>


<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title th:text="${product != null ? product.name + ' - ShopEase' : 'Product Details'}">Product Details</title>
</head>
<body>
    <div th:fragment="content" th:if="${product != null}">
        <div class="row">
            <!-- Product Image -->
            <div class="col-md-6 mb-4">
                <div class="card p-3 text-center">
                    <img th:src="${product.imageUrl}" th:alt="${product.name}" 
                         class="img-fluid rounded" 
                         style="max-width:100%; max-height:400px; object-fit:contain; margin:0 auto;">
                </div>
            </div>
            
            <!-- Product Details -->
            <div class="col-md-6">
                <div class="card p-4">
                    <nav aria-label="breadcrumb">
                        <ol class="breadcrumb">
                            <li class="breadcrumb-item"><a href="/">Home</a></li>
                            <li class="breadcrumb-item"><a th:href="@{/products(category=${product.category})}" th:text="${product.category}">Category</a></li>
                            <li class="breadcrumb-item active" th:text="${product.name}">Product</li>
                        </ol>
                    </nav>
                    
                    <h2 class="mb-3" th:text="${product.name}">Product Name</h2>
                    
                    <div class="mb-3">
                        <span class="badge bg-primary me-2" th:text="${product.brand}">Brand</span>
                        <span class="badge bg-secondary" th:text="${product.category}">Category</span>
                    </div>
                    
                    <h3 class="text-primary mb-4" th:text="'$' + ${product.price}">$0.00</h3>
                    
                    <div class="mb-4">
                        <h5>Description</h5>
                        <p class="text-muted" th:text="${product.description}">Product description goes here.</p>
                    </div>
                    
                    <div class="mb-4">
                        <h5>Availability</h5>
                        <p th:if="${product.stockQuantity > 0}" class="text-success">
                            <i class="fas fa-check-circle me-2"></i>In Stock (<span th:text="${product.stockQuantity}"></span> available)
                        </p>
                        <p th:unless="${product.stockQuantity > 0}" class="text-danger">
                            <i class="fas fa-times-circle me-2"></i>Out of Stock
                        </p>
                    </div>
                    
                    <!-- FIXED: Using form instead of JavaScript -->
                    <form th:action="@{/cart/add/{id}(id=${product.id})}" method="post">
                        <div class="d-flex gap-2">
                            <input type="number" name="quantity" class="form-control w-25" value="1" min="1" th:max="${product.stockQuantity}">
                            <button type="submit" class="btn btn-primary flex-grow-1">
                                <i class="fas fa-shopping-cart me-2"></i>Add to Cart
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
        
        <!-- Related Products -->
        <div class="row mt-5" th:if="${relatedProducts != null and !relatedProducts.isEmpty()}">
            <div class="col-12">
                <h3 class="text-white mb-4">Related Products</h3>
            </div>
            <div class="col-md-3 mb-4" th:each="related : ${relatedProducts}">
                <div class="card product-card h-100">
                    <img th:src="${related.imageUrl}" class="card-img-top" th:alt="${related.name}" style="height:150px; object-fit:contain; padding:10px;">
                    <div class="card-body">
                        <h6 class="card-title" th:text="${related.name}">Product</h6>
                        <p class="text-muted small" th:text="'$' + ${related.price}">$0.00</p>
                        <a th:href="@{/product/{id}(id=${related.id})}" class="btn btn-outline-primary btn-sm w-100">View</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
    
    <div th:unless="${product != null}" class="alert alert-danger">
        Product not found!
    </div>
</body>
</html>

<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Products - ShopEase</title>
</head>
<body>
    <div th:fragment="content">
        <div class="row">
            <!-- Sidebar Filters -->
            <div class="col-md-3">
                <div class="card p-3">
                    <h5 class="mb-3"><i class="fas fa-filter me-2"></i>Categories</h5>
                    <div class="list-group">
                        <a href="/products" class="list-group-item list-group-item-action" 
                           th:classappend="${selectedCategory == null} ? 'active'">
                            All Products
                        </a>
                        <a th:each="cat : ${categories}" 
                           th:href="@{/products(category=${cat})}" 
                           class="list-group-item list-group-item-action"
                           th:classappend="${selectedCategory == cat} ? 'active'"
                           th:text="${cat}">Category</a>
                    </div>
                </div>
            </div>
            
            <!-- Products Grid -->
            <div class="col-md-9">
                <!-- Debug Info (Remove after testing) -->
                <div class="alert alert-info" th:if="${products != null}">
                    Found <strong th:text="${products.size}">0</strong> products
                </div>
                <div class="alert alert-warning" th:if="${products == null or products.isEmpty()}">
                    <i class="fas fa-exclamation-triangle me-2"></i>No products found in database!
                </div>
                
                <div class="row">
                    <div class="col-12 mb-3">
                        <div class="card p-3">
                            <h4 th:if="${selectedCategory}" th:text="${selectedCategory}">Category</h4>
                            <h4 th:unless="${selectedCategory}">All Products</h4>
                        </div>
                    </div>
                    
                    <div class="col-md-4 mb-4" th:each="product : ${products}">
                        <div class="card product-card h-100">
                            <img th:src="${product.imageUrl}" class="card-img-top" th:alt="${product.name}">
                            <div class="card-body">
                                <span class="badge bg-secondary mb-2" th:text="${product.category}">Category</span>
                                <h5 class="card-title" th:text="${product.name}">Product Name</h5>
                                <p class="card-text text-muted small" th:text="${product.description}">Description</p>
                                <div class="d-flex justify-content-between align-items-center mt-3">
                                    <span class="price" th:text="'$' + ${product.price}">$99.99</span>
                                    <a th:href="@{/product/{id}(id=${product.id})}" class="btn btn-primary btn-sm">
                                        <i class="fas fa-eye me-1"></i>View
                                    </a>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>


<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Profile - ShopEase</title>
</head>
<body>
    <div th:fragment="content">
        <div class="row justify-content-center">
            <div class="col-md-8">
                <div class="card p-4">
                    <h3 class="mb-4">My Profile</h3>
                    
                    <div class="mb-3">
                        <label>Name:</label>
                        <p class="form-control-static" th:text="${user.name}"></p>
                    </div>
                    <div class="mb-3">
                        <label>Email:</label>
                        <p class="form-control-static" th:text="${user.email}"></p>
                    </div>
                    <div class="mb-3">
                        <label>Phone:</label>
                        <p class="form-control-static" th:text="${user.phone ?: 'Not provided'}"></p>
                    </div>
                    <div class="mb-3">
                        <label>Address:</label>
                        <p class="form-control-static" th:text="${user.address ?: 'Not provided'}"></p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>


<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Register - ShopEase</title>
</head>
<body>
    <div th:fragment="content">
        <div class="row justify-content-center">
            <div class="col-md-6">
                <div class="card p-4">
                    <h3 class="text-center mb-4">Create Account</h3>
                    
                    <div th:if="${error}" class="alert alert-danger" th:text="${error}"></div>
                    
                    <form method="post" th:action="@{/register}">
                        <div class="mb-3">
                            <label>Name</label>
                            <input type="text" name="name" class="form-control" required>
                        </div>
                        <div class="mb-3">
                            <label>Email</label>
                            <input type="email" name="email" class="form-control" required>
                        </div>
                        <div class="mb-3">
                            <label>Password</label>
                            <input type="password" name="password" class="form-control" required>
                        </div>
                        <button type="submit" class="btn btn-primary w-100">Register</button>
                    </form>
                    
                    <div class="text-center mt-3">
                        <a href="/login">Already have an account?</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>


<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Search - Online Shopping</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 0; padding: 0; }
        nav { background: #333; color: white; padding: 10px; }
        .container { padding: 20px; }
        .product-card { border: 1px solid #ddd; padding: 15px; margin: 10px; border-radius: 5px; }
        button { padding: 8px 16px; background: #007bff; color: white; border: none; border-radius: 4px; cursor: pointer; }
        button:hover { background: #0056b3; }
    </style>
</head>
<body>
    <nav role="navigation">
        <h1>Online Shopping - Search</h1>
        <a href="/" style="color: white; text-decoration: none;">Back to Home</a>
    </nav>
    
    <div class="container">
        <h2>Search Results</h2>
        <p>Showing results for: <strong>electronics</strong></p>
        
        <div class="product-card">
            <h4>Laptop</h4>
            <p>Price: $999.99</p>
            <button type="button">View Details</button>
        </div>
        
        <div class="product-card">
            <h4>Smartphone</h4>
            <p>Price: $699.99</p>
            <button type="button">View Details</button>
        </div>
    </div>
</body>
</html>

# MySQL Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/shopping_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=vtu24372_vick@6306
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# Server
server.port=8080

# Thymeleaf
spring.thymeleaf.cache=false
spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html


<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
                             http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>2.7.18</version>
        <relativePath/>
    </parent>
    
    <groupId>com.ecommerce</groupId>
    <artifactId>online-shopping</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>OnlineShoppingApp</name>
    <description>Online Shopping Application</description>
    
    <properties>
        <java.version>11</java.version>
    </properties>
    
    <dependencies>
        <!-- Spring Boot Starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-thymeleaf</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        
        <!-- Database -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        
        <!-- Thymeleaf extras for security -->
        <dependency>
            <groupId>org.thymeleaf.extras</groupId>
            <artifactId>thymeleaf-extras-springsecurity5</artifactId>
        </dependency>
        
        <!-- Webjars -->
        <dependency>
            <groupId>org.webjars</groupId>
            <artifactId>bootstrap</artifactId>
            <version>5.3.0</version>
        </dependency>
        <dependency>
            <groupId>org.webjars</groupId>
            <artifactId>font-awesome</artifactId>
            <version>6.4.0</version>
        </dependency>
        <dependency>
            <groupId>org.webjars</groupId>
            <artifactId>jquery</artifactId>
            <version>3.7.0</version>
        </dependency>
        <dependency>
            <groupId>org.webjars</groupId>
            <artifactId>webjars-locator-core</artifactId>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>