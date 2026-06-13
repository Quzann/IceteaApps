package com.example.iceteaapps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.iceteaapps.ui.theme.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- Data Models ---
data class Product(
    val id: Int,
    val name: String,
    val price: Int,
    val category: String,
    val imageUrl: String,
    val description: String = "Minuman segar persembahan Icetea Coffee dengan rasa otentik yang menenangkan."
)

data class CartItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val product: Product,
    var quantity: Int,
    val sugar: String = "Normal",
    val ice: String = "Normal"
)

data class Order(
    val id: String,
    val items: List<CartItem>,
    val totalPrice: Int,
    val status: String = "Selesai",
    val date: String = SimpleDateFormat("dd MMM yyyy - HH:mm", Locale.getDefault()).format(Date()),
    val storeName: String = "MINO STORE"
)

data class Voucher(
    val code: String,
    val discountAmount: Int,
    val description: String
)

// --- ViewModel ---
class MainViewModel : ViewModel() {
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _history = MutableStateFlow<List<Order>>(emptyList())
    val history: StateFlow<List<Order>> = _history.asStateFlow()

    private val _currentProduct = MutableStateFlow<Product?>(null)
    val currentProduct: StateFlow<Product?> = _currentProduct.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _appliedVoucher = MutableStateFlow<Voucher?>(null)
    val appliedVoucher: StateFlow<Voucher?> = _appliedVoucher.asStateFlow()

    val availableVouchers = listOf(
        Voucher("DISKON10K", 10000, "Potongan Rp 10.000 tanpa minimum beli"),
        Voucher("ICETEA5K", 5000, "Potongan Rp 5.000 khusus pengguna baru"),
        Voucher("PROMOJUMAT", 15000, "Potongan Rp 15.000 khusus hari Jumat")
    )

    val products = listOf(
        Product(1, "Lemon Tea", 8000, "Tea", "https://images.unsplash.com/photo-1556679343-c7306c1976bc?q=80&w=400"),
        Product(2, "Coffee Latte", 15000, "Coffee", "https://images.unsplash.com/photo-1570968015849-0497e15f3d5f?q=80&w=400"),
        Product(3, "Chocolate", 12000, "Drink", "https://images.unsplash.com/photo-1544787210-228394474fec?q=80&w=400"),
        Product(4, "Thai Tea", 10000, "Tea", "https://images.unsplash.com/photo-1558160074-4d7d8bdf4256?q=80&w=400"),
        Product(5, "Green Tea", 10000, "Tea", "https://images.unsplash.com/photo-1564890369478-c89ca6d9cde9?q=80&w=400"),
        Product(6, "Americano", 12000, "Coffee", "https://images.unsplash.com/photo-1551033406-611cf9a28f67?q=80&w=400"),
        Product(7, "Cappuccino", 15000, "Coffee", "https://images.unsplash.com/photo-1572442388796-11668a67e53d?q=80&w=400"),
        Product(8, "Earl Grey", 12000, "Tea", "https://images.unsplash.com/photo-1594631252845-29fc45865157?q=80&w=400"),
        Product(9, "Milkshake", 18000, "Drink", "https://images.unsplash.com/photo-1572490122747-3968b75cc699?q=80&w=400"),
        Product(10, "Mocha", 16000, "Coffee", "https://images.unsplash.com/photo-1534706936160-d5ee67737249?q=80&w=400")
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(productId: Int) {
        val current = _favoriteIds.value.toMutableSet()
        if (current.contains(productId)) current.remove(productId) else current.add(productId)
        _favoriteIds.value = current
    }

    fun applyVoucher(code: String): Boolean {
        val voucher = availableVouchers.find { it.code.uppercase() == code.uppercase() }
        return if (voucher != null) {
            _appliedVoucher.value = voucher
            true
        } else {
            false
        }
    }

    fun removeVoucher() {
        _appliedVoucher.value = null
    }

    fun setCurrentProduct(product: Product) {
        _currentProduct.value = product
    }

    fun addToCart(product: Product, sugar: String, ice: String, quantity: Int) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == product.id && it.sugar == sugar && it.ice == ice }
        if (index != -1) {
            currentList[index] = currentList[index].copy(quantity = currentList[index].quantity + quantity)
        } else {
            currentList.add(CartItem(product = product, quantity = quantity, sugar = sugar, ice = ice))
        }
        _cartItems.value = currentList
    }

    fun updateQuantity(item: CartItem, delta: Int) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == item.id }
        if (index != -1) {
            val newQuantity = currentList[index].quantity + delta
            if (newQuantity > 0) {
                currentList[index] = currentList[index].copy(quantity = newQuantity)
            } else {
                currentList.removeAt(index)
            }
            _cartItems.value = currentList
        }
    }

    fun checkout() {
        if (_cartItems.value.isEmpty()) return
        val total = getTotalPaymentWithVoucher()
        val newOrder = Order(
            id = "ORD-${System.currentTimeMillis()}",
            items = _cartItems.value.toList(),
            totalPrice = total
        )
        _history.value = listOf(newOrder) + _history.value
        _cartItems.value = emptyList()
        _appliedVoucher.value = null
    }

    fun getTotalPayment(): Int = _cartItems.value.sumOf { it.product.price * it.quantity }
    
    fun getTotalPaymentWithVoucher(): Int {
        val subtotal = getTotalPayment()
        val discount = _appliedVoucher.value?.discountAmount ?: 0
        return (subtotal + 5000 - discount).coerceAtLeast(0)
    }
}

// --- Main Activity ---
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IceteaAppsTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel()
    
    NavHost(navController = navController, startDestination = "login") {
        composable("login") { LoginScreen(
            onLoginClick = { navController.navigate("home") },
            onSignUpClick = { navController.navigate("signup") }
        ) }
        composable("signup") { SignUpScreen(
            onSignUpClick = { navController.navigate("login") },
            onLoginClick = { navController.navigate("login") }
        ) }
        composable("home") { HomeScreen(navController, viewModel) }
        composable("detail") { DetailScreen(
            viewModel = viewModel,
            onBackClick = { navController.popBackStack() },
            onAddToCart = { navController.navigate("cart") }
        ) }
        composable("cart") { CartScreen(
            viewModel = viewModel,
            onBackClick = { navController.popBackStack() },
            onCheckoutClick = { navController.navigate("payment") }
        ) }
        composable("payment") { PaymentScreen(
            viewModel = viewModel,
            onBackClick = { navController.popBackStack() },
            onConfirmClick = { 
                viewModel.checkout()
                navController.navigate("success") 
            }
        ) }
        composable("success") { SuccessScreen(
            onBackHomeClick = { navController.navigate("home") { popUpTo("home") { inclusive = true } } },
            onTrackClick = { navController.navigate("track") }
        ) }
        composable("track") { TrackScreen(onBackClick = { navController.popBackStack() }) }
        composable("profile") { ProfileScreen(navController) }
        composable("history") { HistoryScreen(navController, viewModel) }
    }
}

// --- Screens ---

@Composable
fun LoginScreen(onLoginClick: () -> Unit, onSignUpClick: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize().background(White).safeDrawingPadding()) {
        Canvas(modifier = Modifier.size(350.dp).offset(x = (-100).dp, y = (-100).dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GreenSecondary, GreenBackground),
                    center = Offset(size.width / 3, size.height / 3),
                    radius = size.width
                ),
                radius = size.width / 1.1f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(100.dp))
            Text("Login", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Black, modifier = Modifier.padding(bottom = 40.dp))
            RegistrationField(value = email, onValueChange = { email = it }, label = "Username")
            RegistrationField(value = password, onValueChange = { password = it }, label = "Password", isPassword = true)
            Text("Forgot password?", modifier = Modifier.align(Alignment.End).padding(bottom = 32.dp).clickable {}, color = Gray, fontSize = 14.sp)
            MainButton(text = "Login", onClick = onLoginClick)
            Spacer(modifier = Modifier.height(40.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                SocialIcon(Icons.Default.Email)
                Spacer(modifier = Modifier.width(20.dp))
                SocialIcon(Icons.Default.AccountBox)
                Spacer(modifier = Modifier.width(20.dp))
                SocialIcon(Icons.Default.Face)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Don't have an account? ", color = Black)
                Text("Sign up", color = GreenPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onSignUpClick() })
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SignUpScreen(onSignUpClick: () -> Unit, onLoginClick: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize().background(White).safeDrawingPadding()) {
        Canvas(modifier = Modifier.size(350.dp).offset(x = (-100).dp, y = (-100).dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GreenSecondary, GreenBackground),
                    center = Offset(size.width / 3, size.height / 3),
                    radius = size.width
                ),
                radius = size.width / 1.1f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(100.dp))
            Text("Create Account", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Black, modifier = Modifier.padding(bottom = 32.dp))
            RegistrationField(value = username, onValueChange = { username = it }, label = "Username")
            RegistrationField(value = email, onValueChange = { email = it }, label = "Email")
            RegistrationField(value = phone, onValueChange = { phone = it }, label = "Phone Number")
            RegistrationField(value = password, onValueChange = { password = it }, label = "Password", isPassword = true)
            Spacer(modifier = Modifier.height(16.dp))
            MainButton(text = "Sign up", onClick = onSignUpClick)
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Already have an account? ", color = Black)
                Text("Login", color = GreenPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onLoginClick() })
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun RegistrationField(value: String, onValueChange: (String) -> Unit, label: String, isPassword: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(28.dp),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = if (isPassword) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default,
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = White,
            focusedContainerColor = White,
            unfocusedIndicatorColor = Gray,
            focusedIndicatorColor = GreenPrimary
        )
    )
}

@Composable
fun MainButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(25.dp),
        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
        enabled = enabled
    ) {
        Text(text, fontSize = 16.sp, color = if(enabled) White else Gray, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: MainViewModel) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedCategory by remember { mutableStateOf("All") }
    var isSearchActive by remember { mutableStateOf(false) }
    val searchQuery by viewModel.searchQuery.collectAsState()

    val filteredProducts = viewModel.products.filter { product ->
        (selectedCategory == "All" || product.category == selectedCategory) &&
        (searchQuery.isEmpty() || product.name.contains(searchQuery, ignoreCase = true))
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = White,
                modifier = Modifier.width(300.dp)
            ) {
                AppDrawerContent(
                    onItemClick = { route ->
                        scope.launch { drawerState.close() }
                        if (route.isNotEmpty()) navController.navigate(route)
                    },
                    onLogoutClick = {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        if (isSearchActive) {
                            TextField(
                                value = searchQuery,
                                onValueChange = { viewModel.setSearchQuery(it) },
                                placeholder = { Text("Search drinks...") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { isSearchActive = false })
                            )
                        } else {
                            Text("Icetea Coffee", fontWeight = FontWeight.Bold)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, null)
                        }
                    },
                    actions = {
                        IconButton(onClick = { isSearchActive = !isSearchActive }) { 
                            Icon(if (isSearchActive) Icons.Default.Close else Icons.Default.Search, null) 
                        }
                        IconButton(onClick = { navController.navigate("cart") }) { 
                            BadgedBox(badge = {
                                val cartItems by viewModel.cartItems.collectAsState()
                                val cartCount = cartItems.sumOf { it.quantity }
                                if (cartCount > 0) Badge { Text(cartCount.toString()) }
                            }) {
                                Icon(Icons.Default.ShoppingCart, null)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
                )
            },
            bottomBar = { AppBottomBar(navController, "home") }
        ) { padding ->
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                Text("Category", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row(modifier = Modifier.padding(vertical = 12.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val categories = listOf("All", "Coffee", "Tea", "Drink")
                    categories.forEach { category ->
                        CategoryChip(category, selectedCategory == category) { selectedCategory = category }
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredProducts) { product ->
                        val favorites by viewModel.favoriteIds.collectAsState()
                        ProductCard(
                            name = product.name, 
                            price = "Rp ${String.format(Locale.getDefault(), "%,d", product.price)}",
                            imageUrl = product.imageUrl,
                            isFavorite = favorites.contains(product.id),
                            onFavoriteClick = { viewModel.toggleFavorite(product.id) },
                            onClick = { 
                                viewModel.setCurrentProduct(product)
                                navController.navigate("detail") 
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppDrawerContent(onItemClick: (String) -> Unit, onLogoutClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(60.dp), shape = CircleShape, color = GreenPrimary) {
                Icon(Icons.Default.Person, null, modifier = Modifier.padding(12.dp), tint = White)
            }
            Column(modifier = Modifier.padding(start = 16.dp)) {
                Text("Diva Icetea", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Lihat Profil", color = Gray, fontSize = 14.sp, modifier = Modifier.clickable { onItemClick("profile") })
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        val menuItems = listOf(
            DrawerItemData(Icons.Default.Home, "Beranda", "home"),
            DrawerItemData(Icons.AutoMirrored.Filled.ListAlt, "Pesanan Saya", "history"),
            DrawerItemData(Icons.Default.Percent, "Promo", ""),
            DrawerItemData(Icons.Default.LocationOn, "Alamat Saya", ""),
            DrawerItemData(Icons.Default.Payment, "Pembayaran", "payment"),
            DrawerItemData(Icons.Default.Notifications, "Notifikasi", ""),
            DrawerItemData(Icons.Default.Moped, "Lacak Pesanan", "track"),
            DrawerItemData(Icons.AutoMirrored.Filled.HelpOutline, "Bantuan", ""),
            DrawerItemData(Icons.Default.Settings, "Pengaturan", "")
        )
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(menuItems) { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onItemClick(item.route) }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(item.icon, null, tint = Black, modifier = Modifier.size(24.dp))
                    Text(item.text, modifier = Modifier.padding(start = 24.dp), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth().height(45.dp).clickable { onLogoutClick() },
            shape = RoundedCornerShape(22.dp),
            color = GreenLight
        ) {
            Box(contentAlignment = Alignment.Center) { Text("Keluar", color = Black, fontWeight = FontWeight.Bold) }
        }
    }
}

data class DrawerItemData(val icon: ImageVector, val text: String, val route: String)

@Composable
fun AppBottomBar(navController: NavController, currentRoute: String) {
    NavigationBar(containerColor = White) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Home") },
            selected = currentRoute == "home",
            onClick = { navController.navigate("home") { popUpTo("home") { inclusive = true } } }
        )
        NavigationBarItem(
            icon = { Icon(Icons.AutoMirrored.Filled.ListAlt, null) },
            label = { Text("Order") },
            selected = currentRoute == "history",
            onClick = { navController.navigate("history") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, null) },
            label = { Text("Profile") },
            selected = currentRoute == "profile",
            onClick = { navController.navigate("profile") }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryChip(name: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (selected) GreenPrimary else GreenLight,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.padding(end = 4.dp)
    ) {
        Text(
            text = name,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            color = if (selected) White else GreenPrimary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}

@Composable
fun ProductCard(name: String, price: String, imageUrl: String, isFavorite: Boolean, onFavoriteClick: () -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                    contentScale = ContentScale.Crop
                )
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).background(White.copy(alpha = 0.6f), CircleShape).size(32.dp)
                ) {
                    Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = GreenPrimary, modifier = Modifier.size(20.dp))
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = name, fontWeight = FontWeight.Bold)
                Text(text = price, color = GreenPrimary, fontSize = 14.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onClick, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Add, null, tint = GreenPrimary) }
                }
            }
        }
    }
}

@Composable
fun DetailScreen(viewModel: MainViewModel, onBackClick: () -> Unit, onAddToCart: () -> Unit) {
    val product = viewModel.currentProduct.collectAsState().value ?: return
    val favorites by viewModel.favoriteIds.collectAsState()
    val isFavorite = favorites.contains(product.id)
    
    var sugar by remember { mutableStateOf("Normal") }
    var ice by remember { mutableStateOf("Normal") }
    var quantity by remember { mutableIntStateOf(1) }
    val scrollState = rememberScrollState()

    Scaffold(
        bottomBar = {
            Surface(
                modifier = Modifier.padding(16.dp).navigationBarsPadding()
            ) {
                MainButton(text = "Tambahkan ke keranjang", onClick = {
                    viewModel.addToCart(product, sugar, ice, quantity)
                    onAddToCart()
                })
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(GreenLight)
                .verticalScroll(scrollState)
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = onBackClick, modifier = Modifier.background(White.copy(alpha = 0.5f), CircleShape)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                    IconButton(onClick = { viewModel.toggleFavorite(product.id) }, modifier = Modifier.background(White.copy(alpha = 0.5f), CircleShape)) {
                        Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = GreenPrimary)
                    }
                }
            }
            
            Surface(
                modifier = Modifier.fillMaxSize().offset(y = (-20).dp),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = White
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(product.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Text("Rp ${String.format(Locale.getDefault(), "%,d", product.price)}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Ukuran", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Row(modifier = Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CategoryChip("Regular", sugar == "Normal") { sugar = "Normal" }
                        CategoryChip("Large", sugar == "Less") { sugar = "Less" }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Jumlah", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 12.dp)) {
                        IconButton(onClick = { if(quantity > 1) quantity-- }, modifier = Modifier.size(32.dp).background(GreenLight, CircleShape)) { Icon(Icons.Default.Remove, null, tint = GreenPrimary) }
                        Text(quantity.toString(), modifier = Modifier.padding(horizontal = 20.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { quantity++ }, modifier = Modifier.size(32.dp).background(GreenLight, CircleShape)) { Icon(Icons.Default.Add, null, tint = GreenPrimary) }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Tentang Espresso", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        text = product.description,
                        color = Gray,
                        modifier = Modifier.padding(top = 8.dp),
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(viewModel: MainViewModel, onBackClick: () -> Unit, onCheckoutClick: () -> Unit) {
    val cartItems by viewModel.cartItems.collectAsState()
    val appliedVoucher by viewModel.appliedVoucher.collectAsState()
    var voucherInput by remember { mutableStateOf("") }
    var voucherError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Keranjang", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = { Text("Ubah", color = GreenPrimary, modifier = Modifier.padding(end = 16.dp)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.padding(16.dp).navigationBarsPadding()
            ) {
                MainButton(text = "Lanjut ke Checkout", onClick = onCheckoutClick, enabled = cartItems.isNotEmpty())
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(GreenLight)) {
            if (cartItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Keranjang Anda kosong", color = Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f).padding(16.dp)) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 16.dp)) {
                            Checkbox(checked = true, onCheckedChange = {})
                            Text("Pilih semua", fontWeight = FontWeight.Medium)
                        }
                    }
                    items(cartItems) { item ->
                        CartItemRow(item, onUpdate = { delta -> viewModel.updateQuantity(item, delta) })
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                        Text("Gunakan Voucher", fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = voucherInput,
                                onValueChange = { voucherInput = it; voucherError = false },
                                placeholder = { Text("Kode Promo") },
                                modifier = Modifier.weight(1f),
                                isError = voucherError,
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = { 
                                    if (!viewModel.applyVoucher(voucherInput)) voucherError = true
                                    else voucherInput = ""
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                            ) {
                                Text("Pakai")
                            }
                        }
                        AnimatedVisibility(visible = appliedVoucher != null) {
                            appliedVoucher?.let {
                                Card(colors = CardDefaults.cardColors(containerColor = GreenTertiary), modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(it.code, fontWeight = FontWeight.Bold)
                                            Text(it.description, fontSize = 12.sp)
                                        }
                                        IconButton(onClick = { viewModel.removeVoucher() }) { Icon(Icons.Default.Close, null) }
                                    }
                                }
                            }
                        }
                    }
                }
                
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = White
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        SummaryRow("Subtotal (${cartItems.sumOf { it.quantity }} item)", "Rp ${String.format(Locale.getDefault(), "%,d", viewModel.getTotalPayment())}")
                        SummaryRow("Diskon", "-Rp ${String.format(Locale.getDefault(), "%,d", appliedVoucher?.discountAmount ?: 0)}")
                        SummaryRow("Biaya Pengiriman", "Rp 5.000")
                        SummaryRow("Total", "Rp ${String.format(Locale.getDefault(), "%,d", viewModel.getTotalPaymentWithVoucher())}", isBold = true)
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String, isBold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = if(isBold) Black else Gray, fontWeight = if(isBold) FontWeight.Bold else FontWeight.Normal)
        Text(value, color = if(isBold) GreenPrimary else Black, fontWeight = if(isBold) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
fun CartItemRow(item: CartItem, onUpdate: (Int) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = true, onCheckedChange = {})
            AsyncImage(
                model = item.product.imageUrl,
                contentDescription = item.product.name,
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(item.product.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Rp ${String.format(Locale.getDefault(), "%,d", item.product.price)}", color = Gray, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    IconButton(onClick = { onUpdate(-1) }, modifier = Modifier.size(24.dp).background(GreenLight, CircleShape)) { Icon(Icons.Default.Remove, null, modifier = Modifier.size(14.dp), tint = GreenPrimary) }
                    Text(item.quantity.toString(), modifier = Modifier.padding(horizontal = 12.dp), fontWeight = FontWeight.Bold)
                    IconButton(onClick = { onUpdate(1) }, modifier = Modifier.size(24.dp).background(GreenLight, CircleShape)) { Icon(Icons.Default.Add, null, modifier = Modifier.size(14.dp), tint = GreenPrimary) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(viewModel: MainViewModel, onBackClick: () -> Unit, onConfirmClick: () -> Unit) {
    val scrollState = rememberScrollState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pesan", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.padding(16.dp).navigationBarsPadding()
            ) {
                MainButton(text = "Order", onClick = onConfirmClick)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(GreenLight).padding(16.dp).verticalScroll(scrollState)) {
            // Delivery Toggle
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = Color(0xFFE0E0E0)) {
                Row {
                    Box(modifier = Modifier.weight(1f).padding(4.dp).background(GreenPrimary, RoundedCornerShape(8.dp)).padding(8.dp), contentAlignment = Alignment.Center) {
                        Text("Delivery", color = White, fontWeight = FontWeight.Bold)
                    }
                    Box(modifier = Modifier.weight(1f).padding(4.dp).padding(8.dp), contentAlignment = Alignment.Center) {
                        Text("Pickup", color = Gray)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = White)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Alamat Pengiriman", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                        Icon(Icons.Default.LocationOn, null, tint = GreenPrimary, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.padding(start = 8.dp).weight(1f)) {
                            Text("Rumah", fontWeight = FontWeight.Bold)
                            Text("Jl. Icetea No. 12, Jakarta Selatan", color = Gray, fontSize = 12.sp)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = White)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ringkasan Pesanan", fontWeight = FontWeight.Bold)
                    viewModel.cartItems.collectAsState().value.forEach { item ->
                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text("${item.quantity}x", fontWeight = FontWeight.Bold, color = GreenPrimary)
                            Text(item.product.name, modifier = Modifier.padding(start = 8.dp).weight(1f))
                            Text("Rp ${String.format(Locale.getDefault(), "%,d", item.product.price * item.quantity)}")
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SummaryRow("Total Pembayaran", "Rp ${String.format(Locale.getDefault(), "%,d", viewModel.getTotalPaymentWithVoucher())}", isBold = true)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun SuccessScreen(onBackHomeClick: () -> Unit, onTrackClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(White).safeDrawingPadding(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(modifier = Modifier.size(100.dp), shape = CircleShape, color = GreenPrimary) {
                Icon(Icons.Default.Check, null, modifier = Modifier.padding(20.dp).size(60.dp), tint = White)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("Pesanan Berhasil!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Pesanan anda sedang disiapkan", color = Gray)
            Spacer(modifier = Modifier.height(48.dp))
            MainButton(text = "Track Order", onClick = onTrackClick, modifier = Modifier.padding(horizontal = 48.dp))
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onBackHomeClick) { Text("Back to Home", color = GreenPrimary) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackScreen(onBackClick: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lacak Pesanan", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f).background(GreenTertiary), contentAlignment = Alignment.Center) {
                // Completely Native Simulated Map View to ensure NO force closes
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(200.dp).background(White.copy(alpha = 0.5f), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Map, null, modifier = Modifier.size(100.dp), tint = GreenPrimary)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Posisi Kurir: Sedang di jalan", color = GreenPrimary, fontWeight = FontWeight.Bold)
                    Text("Estimasi tiba: 10 Menit", fontSize = 14.sp, color = Color.Gray)
                }
                
                Surface(
                    modifier = Modifier.align(Alignment.TopCenter).padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = White,
                    shadowElevation = 4.dp
                ) {
                    Text("Pesanan Anda sedang dikirim oleh kurir", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 12.sp)
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Status Pesanan", fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                        Icon(Icons.Default.Moped, null, tint = GreenPrimary)
                        Text("Kurir dalam perjalanan ke rumah anda", modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    val scrollState = rememberScrollState()
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Profile", fontWeight = FontWeight.Bold) }) },
        bottomBar = { AppBottomBar(navController, "profile") }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp).verticalScroll(scrollState), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(modifier = Modifier.size(100.dp), shape = CircleShape, color = GreenTertiary) {
                Icon(Icons.Default.Person, null, modifier = Modifier.padding(20.dp).size(60.dp), tint = GreenPrimary)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Diva Icetea", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("diva@example.com", color = Gray)
            Spacer(modifier = Modifier.height(32.dp))
            ProfileItem(Icons.Default.Settings, "Settings")
            ProfileItem(Icons.Default.Info, "Help Center")
            ProfileItem(Icons.AutoMirrored.Filled.Logout, "Logout") {
                navController.navigate("login") { popUpTo(0) }
            }
        }
    }
}

@Composable
fun ProfileItem(icon: ImageVector, text: String, onClick: () -> Unit = {}) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).clickable { onClick() }, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = GreenPrimary)
        Text(text, modifier = Modifier.padding(start = 16.dp).weight(1f), fontWeight = FontWeight.Medium)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Gray)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavController, viewModel: MainViewModel) {
    val history by viewModel.history.collectAsState()
    var selectedFilter by remember { mutableStateOf("Home") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("My Orders", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = GreenBackground)
            )
        },
        bottomBar = { AppBottomBar(navController, "history") },
        containerColor = GreenBackground
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Category Filters (matching Figma)
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf("Home", "Speanan", "Coffee", "Jalaut", "Pesannan")
                filters.forEach { filter ->
                    CategoryChip(
                        name = filter,
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter }
                    )
                }
            }

            if (history.isEmpty()) {
                // Empty State matching Figma
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Assignment,
                            contentDescription = null,
                            modifier = Modifier.size(120.dp),
                            tint = GreenPrimary.copy(alpha = 0.5f)
                        )
                        Icon(
                            imageVector = Icons.Default.ShoppingBag,
                            contentDescription = null,
                            modifier = Modifier.size(60.dp).offset(x = 30.dp, y = 30.dp),
                            tint = GreenPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Belum ada pesanan", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Black)
                    Text(
                        "Ayo, disit komanaan nakal kolas essenatog!",
                        color = Gray,
                        modifier = Modifier.padding(horizontal = 48.dp, vertical = 8.dp),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { navController.navigate("home") },
                        modifier = Modifier.fillMaxWidth(0.8f).height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Explore", color = White, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // History List matching Figma
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(history) { order ->
                        HistoryItemCard(order)
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryItemCard(order: Order) {
    val firstItem = order.items.first()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Store Name and Date
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(order.storeName, fontWeight = FontWeight.ExtraBold, color = Black, fontSize = 12.sp)
                Text(order.date, color = Gray, fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Item Info
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = firstItem.product.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                    Text(firstItem.product.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("${firstItem.product.category} • ${firstItem.quantity} Item", color = Gray, fontSize = 12.sp)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    // Status Badge (matching Figma color style)
                    Surface(
                        color = Color(0xFFFFF9C4), // Light Yellow
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "Senend", // Matching dummy text in Figma
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFBC02D)
                        )
                    }
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = GreenLight)
            
            // Footer: Total and Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Total Pendegaraten", fontSize = 11.sp, color = Gray)
                    Text("Rp ${String.format(Locale.getDefault(), "%,d", order.totalPrice)}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {},
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(36.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Gray.copy(alpha = 0.5f))
                    ) {
                        Text("Late Lako", fontSize = 12.sp, color = Black)
                    }
                    Button(
                        onClick = {},
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(36.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                    ) {
                        Text("Renesies", fontSize = 12.sp, color = White)
                    }
                }
            }
        }
    }
}

@Composable
fun SocialIcon(icon: ImageVector) {
    Surface(
        modifier = Modifier.size(45.dp),
        shape = CircleShape,
        color = White,
        border = androidx.compose.foundation.BorderStroke(1.dp, LightGray)
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(24.dp)) }
    }
}
