package com.example.pcpartsshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pcpartsshop.ui.theme.PCPartsShopTheme
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PCPartsShopApp()
        }
    }
}

/* ----------------------------- DATA MODELS ----------------------------- */

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: Double,
    @DrawableRes val imageRes: Int,
    val specs: List<String>,
    val description: String
)

data class CartItem(
    val product: Product,
    var quantity: Int
)

enum class SortOption(val label: String) {
    NAME_ASC("Name: A to Z"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low")
}

val sampleProducts = listOf(
    // CPUs
    Product(
        id = 1,
        name = "AMD Ryzen 5 5600X",
        category = "CPU",
        price = 189.99,
        imageRes = R.drawable.cpu_1,
        specs = listOf("6 Cores / 12 Threads", "AM4 Socket", "Boost up to 4.6 GHz", "Great budget gaming CPU"),
        description = "A strong value processor for gaming and everyday productivity."
    ),
    Product(
        id = 2,
        name = "AMD Ryzen 7 5700X",
        category = "CPU",
        price = 239.99,
        imageRes = R.drawable.cpu_2,
        specs = listOf("8 Cores / 16 Threads", "AM4 Socket", "Boost up to 4.6 GHz", "Efficient performance"),
        description = "A balanced CPU for gaming, streaming, and multitasking."
    ),
    Product(
        id = 3,
        name = "AMD Ryzen 7 7800X3D",
        category = "CPU",
        price = 499.99,
        imageRes = R.drawable.cpu_3,
        specs = listOf("8 Cores / 16 Threads", "AM5 Socket", "3D V-Cache", "Excellent gaming performance"),
        description = "A premium gaming processor known for outstanding frame rates."
    ),
    Product(
        id = 4,
        name = "AMD Ryzen 9 7900X",
        category = "CPU",
        price = 549.99,
        imageRes = R.drawable.cpu_4,
        specs = listOf("12 Cores / 24 Threads", "AM5 Socket", "Boost up to 5.6 GHz", "Great for creators"),
        description = "A powerful CPU for gaming, editing, and heavy workloads."
    ),
    Product(
        id = 5,
        name = "AMD Ryzen 9 7950X",
        category = "CPU",
        price = 699.99,
        imageRes = R.drawable.cpu_5,
        specs = listOf("16 Cores / 32 Threads", "AM5 Socket", "Boost up to 5.7 GHz", "High-end performance"),
        description = "A top-tier Ryzen processor for demanding productivity and enthusiast builds."
    ),

    // GPUs
    Product(
        id = 6,
        name = "NVIDIA RTX 4060",
        category = "GPU",
        price = 399.99,
        imageRes = R.drawable.gpu_1,
        specs = listOf("8GB GDDR6", "DLSS Support", "Ray Tracing", "Good 1080p gaming"),
        description = "A modern entry-level graphics card for 1080p gaming."
    ),
    Product(
        id = 7,
        name = "NVIDIA RTX 4060 Ti",
        category = "GPU",
        price = 529.99,
        imageRes = R.drawable.gpu_2,
        specs = listOf("8GB GDDR6", "DLSS 3", "Ray Tracing", "Efficient power use"),
        description = "A solid choice for high-refresh 1080p and light 1440p gaming."
    ),
    Product(
        id = 8,
        name = "NVIDIA RTX 4070",
        category = "GPU",
        price = 699.99,
        imageRes = R.drawable.gpu_3,
        specs = listOf("12GB GDDR6X", "DLSS 3", "Ray Tracing", "Strong 1440p performance"),
        description = "A capable graphics card for smooth 1440p gaming."
    ),
    Product(
        id = 9,
        name = "NVIDIA RTX 4070 Super",
        category = "GPU",
        price = 799.99,
        imageRes = R.drawable.gpu_4,
        specs = listOf("12GB GDDR6X", "DLSS 3", "Ray Tracing", "Excellent 1440p performance"),
        description = "A strong GPU for high-quality 1440p gaming."
    ),
    Product(
        id = 10,
        name = "NVIDIA RTX 4080 Super",
        category = "GPU",
        price = 1399.99,
        imageRes = R.drawable.gpu_5,
        specs = listOf("16GB GDDR6X", "DLSS 3", "Ray Tracing", "Great 4K performance"),
        description = "A high-end GPU for 4K gaming and creator workloads."
    ),

    // Motherboards
    Product(
        id = 11,
        name = "ASUS Prime B550M-A",
        category = "Motherboard",
        price = 139.99,
        imageRes = R.drawable.motherboard_1,
        specs = listOf("AM4 Socket", "DDR4 Support", "Micro-ATX", "PCIe 4.0 Support"),
        description = "A budget-friendly motherboard for Ryzen AM4 builds."
    ),
    Product(
        id = 12,
        name = "MSI B550 Tomahawk",
        category = "Motherboard",
        price = 189.99,
        imageRes = R.drawable.motherboard_2,
        specs = listOf("AM4 Socket", "DDR4 Support", "ATX Form Factor", "Strong VRM design"),
        description = "A dependable motherboard for mid-range Ryzen systems."
    ),
    Product(
        id = 13,
        name = "Gigabyte B550 Aorus Elite",
        category = "Motherboard",
        price = 179.99,
        imageRes = R.drawable.motherboard_3,
        specs = listOf("AM4 Socket", "DDR4 Support", "PCIe 4.0", "Good expansion options"),
        description = "A balanced board for gaming and productivity builds."
    ),
    Product(
        id = 14,
        name = "ASUS TUF Gaming B650-Plus",
        category = "Motherboard",
        price = 249.99,
        imageRes = R.drawable.motherboard_4,
        specs = listOf("AM5 Socket", "DDR5 Support", "PCIe 4.0", "Durable components"),
        description = "A modern AM5 motherboard for Ryzen 7000 series CPUs."
    ),
    Product(
        id = 15,
        name = "MSI B650 Gaming Plus WiFi",
        category = "Motherboard",
        price = 229.99,
        imageRes = R.drawable.motherboard_5,
        specs = listOf("AM5 Socket", "DDR5 Support", "Wi-Fi Included", "ATX Form Factor"),
        description = "A good-value AM5 board with wireless connectivity."
    ),

    // RAM
    Product(
        id = 16,
        name = "Corsair Vengeance 16GB DDR4",
        category = "RAM",
        price = 59.99,
        imageRes = R.drawable.ram_1,
        specs = listOf("16GB Kit", "DDR4", "3200 MHz", "Reliable performance"),
        description = "Affordable memory for budget gaming and office PCs."
    ),
    Product(
        id = 17,
        name = "Kingston Fury Beast 16GB DDR4",
        category = "RAM",
        price = 64.99,
        imageRes = R.drawable.ram_2,
        specs = listOf("16GB Kit", "DDR4", "3600 MHz", "Low-profile design"),
        description = "Fast DDR4 memory for gaming builds."
    ),
    Product(
        id = 18,
        name = "G.Skill Ripjaws V 32GB DDR4",
        category = "RAM",
        price = 89.99,
        imageRes = R.drawable.ram_3,
        specs = listOf("32GB Kit", "DDR4", "3600 MHz", "Great value"),
        description = "A reliable 32GB DDR4 kit for gaming and multitasking."
    ),
    Product(
        id = 19,
        name = "Corsair Vengeance RGB Pro 32GB DDR4",
        category = "RAM",
        price = 119.99,
        imageRes = R.drawable.ram_4,
        specs = listOf("32GB Kit", "DDR4", "3600 MHz", "RGB Lighting"),
        description = "Stylish DDR4 memory with strong everyday performance."
    ),
    Product(
        id = 20,
        name = "Corsair Vengeance 32GB DDR5",
        category = "RAM",
        price = 139.99,
        imageRes = R.drawable.ram_5,
        specs = listOf("32GB Kit", "DDR5", "6000 MHz", "Low-profile heat spreader"),
        description = "Fast DDR5 memory for modern gaming PCs."
    ),

    // Storage
    Product(
        id = 21,
        name = "Kingston NV2 1TB SSD",
        category = "Storage",
        price = 79.99,
        imageRes = R.drawable.storage_1,
        specs = listOf("1TB Capacity", "NVMe M.2", "PCIe 4.0", "Budget-friendly"),
        description = "A simple and affordable NVMe drive for everyday storage."
    ),
    Product(
        id = 22,
        name = "Crucial P3 Plus 1TB SSD",
        category = "Storage",
        price = 89.99,
        imageRes = R.drawable.storage_2,
        specs = listOf("1TB Capacity", "NVMe M.2", "PCIe 4.0", "Good value"),
        description = "A good-value SSD for gaming and general use."
    ),
    Product(
        id = 23,
        name = "WD Blue SN580 1TB SSD",
        category = "Storage",
        price = 94.99,
        imageRes = R.drawable.storage_3,
        specs = listOf("1TB Capacity", "NVMe M.2", "PCIe 4.0", "Efficient performance"),
        description = "A reliable storage option for mainstream builds."
    ),
    Product(
        id = 24,
        name = "WD Black SN850X 1TB SSD",
        category = "Storage",
        price = 129.99,
        imageRes = R.drawable.storage_4,
        specs = listOf("1TB Capacity", "NVMe M.2", "PCIe 4.0", "Gaming-focused SSD"),
        description = "A fast SSD designed for gaming PCs."
    ),
    Product(
        id = 25,
        name = "Samsung 980 Pro 1TB SSD",
        category = "Storage",
        price = 139.99,
        imageRes = R.drawable.storage_5,
        specs = listOf("1TB Capacity", "NVMe M.2", "PCIe 4.0", "High performance"),
        description = "A premium SSD with fast read and write speeds."
    )
)

/* ----------------------------- MAIN APP ----------------------------- */

@Composable
fun PCPartsShopApp() {
    var currentScreen by remember { mutableStateOf("greeting") }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }

    val cartItems = remember { mutableStateListOf<CartItem>() }

    PCPartsShopTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentScreen) {
                "greeting" -> GreetingScreen(
                    onStartClick = {
                        currentScreen = "home"
                    }
                )

                "home" -> HomeScreen(
                    products = sampleProducts,
                    cartCount = cartItems.sumOf { it.quantity },
                    onProductClick = { product ->
                        selectedProduct = product
                        currentScreen = "product"
                    },
                    onCartClick = {
                        currentScreen = "cart"
                    }
                )

                "product" -> {
                    selectedProduct?.let { product ->
                        ProductDetailScreen(
                            product = product,
                            onBackClick = {
                                currentScreen = "home"
                            },
                            onAddToCart = { quantity ->
                                addToCart(cartItems, product, quantity)
                            },
                            onBuyNow = { quantity ->
                                addToCart(cartItems, product, quantity)
                                currentScreen = "cart"
                            },
                            onCartClick = {
                                currentScreen = "cart"
                            }
                        )
                    }
                }

                "cart" -> CartScreen(
                    cartItems = cartItems,
                    onBackClick = {
                        currentScreen = "home"
                    },
                    onIncreaseQuantity = { item ->
                        item.quantity++
                    },
                    onDecreaseQuantity = { item ->
                        if (item.quantity > 1) {
                            item.quantity--
                        } else {
                            cartItems.remove(item)
                        }
                    },
                    onRemoveItem = { item ->
                        cartItems.remove(item)
                    }
                )
            }
        }
    }
}

/* CartCalc */

fun addToCart(
    cartItems: SnapshotStateList<CartItem>,
    product: Product,
    quantity: Int
) {
    val existingItem = cartItems.find { it.product.id == product.id }

    if (existingItem != null) {
        existingItem.quantity += quantity
    } else {
        cartItems.add(CartItem(product, quantity))
    }
}

fun formatPrice(price: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.CANADA)
    return formatter.format(price)
}

/* GreetingScreen*/

@Composable
fun GreetingScreen(
    onStartClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.welcome_bg),
            contentDescription = "Welcome background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "PCPartsShop",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Your one-stop shop for PC parts",
                fontSize = 18.sp,
                color = Color(0xFFDDDDDD),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = onStartClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7B2CBF)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Let's Go!",
                    fontSize = 18.sp,
                    color = Color.White
                )
            }
        }
    }
}

/*HomeScreen */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    products: List<Product>,
    cartCount: Int,
    onProductClick: (Product) -> Unit,
    onCartClick: () -> Unit
) {
    val categories = listOf("All") + products.map { it.category }.distinct()

    var selectedCategory by remember { mutableStateOf("All") }
    var selectedSortOption by remember { mutableStateOf(SortOption.NAME_ASC) }
    var expanded by remember { mutableStateOf(false) }

    val filteredProducts = products
        .filter {
            selectedCategory == "All" || it.category == selectedCategory
        }
        .let { list ->
            when (selectedSortOption) {
                SortOption.NAME_ASC -> list.sortedBy { it.name }
                SortOption.PRICE_LOW_HIGH -> list.sortedBy { it.price }
                SortOption.PRICE_HIGH_LOW -> list.sortedByDescending { it.price }
            }
        }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "PCPartsShop",
                    fontWeight = FontWeight.Bold
                )
            },
            actions = {
                Box {
                    IconButton(onClick = onCartClick) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Cart"
                        )
                    }

                    if (cartCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(20.dp)
                                .background(Color.Red, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cartCount.toString(),
                                color = Color.White,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        )

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Shop PC Parts",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Choose components for your next build",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    CategoryChip(
                        category = category,
                        selected = category == selectedCategory,
                        onClick = {
                            selectedCategory = category
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = {
                    expanded = !expanded
                }
            ) {
                OutlinedTextField(
                    value = selectedSortOption.label,
                    onValueChange = {},
                    readOnly = true,
                    label = {
                        Text("Sort By")
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = {
                        expanded = false
                    }
                ) {
                    SortOption.values().forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(option.label)
                            },
                            onClick = {
                                selectedSortOption = option
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredProducts) { product ->
                    ProductCard(
                        product = product,
                        onClick = {
                            onProductClick(product)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryChip(
    category: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (selected) Color(0xFF7B2CBF) else MaterialTheme.colorScheme.surface
    val textColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(50),
        color = backgroundColor,
        shadowElevation = 3.dp
    ) {
        Text(
            text = category,
            color = textColor,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = product.imageRes),
                contentDescription = product.name,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = product.category,
                    fontSize = 12.sp,
                    color = Color(0xFF7B2CBF),
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = product.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = product.specs.firstOrNull() ?: "",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = formatPrice(product.price),
                    fontSize = 17.sp,
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/* ProductDetailScreen */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    onBackClick: () -> Unit,
    onAddToCart: (Int) -> Unit,
    onBuyNow: (Int) -> Unit,
    onCartClick: () -> Unit
) {
    var quantity by remember { mutableStateOf(1) }
    var showAddedMessage by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = {
                Text("Product Details")
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            actions = {
                IconButton(onClick = onCartClick) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Cart"
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Image(
                    painter = painterResource(id = product.imageRes),
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = product.category,
                    fontSize = 14.sp,
                    color = Color(0xFF7B2CBF),
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = product.name,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = formatPrice(product.price),
                    fontSize = 24.sp,
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = product.description,
                    fontSize = 15.sp,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Specifications",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                product.specs.forEach { spec ->
                    Text(
                        text = "• $spec",
                        fontSize = 15.sp,
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Quantity",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (quantity > 1) quantity--
                        },
                        modifier = Modifier
                            .background(Color.LightGray, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Decrease quantity"
                        )
                    }

                    Text(
                        text = quantity.toString(),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    IconButton(
                        onClick = {
                            quantity++
                        },
                        modifier = Modifier
                            .background(Color.LightGray, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Increase quantity"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        onAddToCart(quantity)
                        showAddedMessage = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7B2CBF)
                    )
                ) {
                    Text(
                        text = "Add to Cart",
                        fontSize = 17.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        onBuyNow(quantity)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Buy Now",
                        fontSize = 17.sp
                    )
                }

                if (showAddedMessage) {
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Added to cart successfully!",
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/* CartScreen */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cartItems: SnapshotStateList<CartItem>,
    onBackClick: () -> Unit,
    onIncreaseQuantity: (CartItem) -> Unit,
    onDecreaseQuantity: (CartItem) -> Unit,
    onRemoveItem: (CartItem) -> Unit
) {
    val subtotal = cartItems.sumOf { it.product.price * it.quantity }
    val tax = subtotal * 0.13
    val shipping = if (cartItems.isEmpty()) 0.0 else if (subtotal >= 500.0) 0.0 else 25.0
    val grandTotal = subtotal + tax + shipping

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = {
                Text("Your Cart")
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        )

        if (cartItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Empty cart",
                    modifier = Modifier.size(80.dp),
                    tint = Color.Gray
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Your cart is empty",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Add some parts and start building your dream PC.",
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartItems) { item ->
                    CartItemCard(
                        item = item,
                        onIncreaseQuantity = {
                            onIncreaseQuantity(item)
                        },
                        onDecreaseQuantity = {
                            onDecreaseQuantity(item)
                        },
                        onRemoveItem = {
                            onRemoveItem(item)
                        }
                    )
                }
            }

            CartSummary(
                subtotal = subtotal,
                tax = tax,
                shipping = shipping,
                grandTotal = grandTotal
            )
        }
    }
}

@Composable
fun CartItemCard(
    item: CartItem,
    onIncreaseQuantity: () -> Unit,
    onDecreaseQuantity: () -> Unit,
    onRemoveItem: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = item.product.imageRes),
                contentDescription = item.product.name,
                modifier = Modifier
                    .size(78.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.product.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = formatPrice(item.product.price),
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDecreaseQuantity,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Decrease"
                        )
                    }

                    Text(
                        text = item.quantity.toString(),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    IconButton(
                        onClick = onIncreaseQuantity,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Increase"
                        )
                    }
                }
            }

            IconButton(onClick = onRemoveItem) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = Color.Red
                )
            }
        }
    }
}

@Composable
fun CartSummary(
    subtotal: Double,
    tax: Double,
    shipping: Double,
    grandTotal: Double
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "Order Summary",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            SummaryRow(
                label = "Subtotal",
                amount = subtotal
            )

            SummaryRow(
                label = "Tax 13%",
                amount = tax
            )

            SummaryRow(
                label = "Shipping",
                amount = shipping
            )

            Divider(modifier = Modifier.padding(vertical = 12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Grand Total",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = formatPrice(grandTotal),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    // Checkout action can be added here
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7B2CBF)
                )
            ) {
                Text(
                    text = "Checkout",
                    fontSize = 17.sp
                )
            }
        }
    }
}

@Composable
fun SummaryRow(
    label: String,
    amount: Double
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 16.sp
        )

        Text(
            text = formatPrice(amount),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}