package com.example.gloweeskin_a188816.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.gloweeskin_a188816.GridSpacingItemDecoration;
import com.example.gloweeskin_a188816.R;
import com.example.gloweeskin_a188816.adapter.AllProductsAdapter;
import com.example.gloweeskin_a188816.models.ModelProduk;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CarianProdukFragment extends Fragment {
    RecyclerView allProdRec;
    List<ModelProduk> modelProdukList;
    AllProductsAdapter allProductsAdapter;
    FirebaseFirestore db;
    AlertDialog dialog;
    Button lastClickedButton;
    Button btnFilter;
    Button btnSemuaProduk;
    EditText searchBox;
    Handler searchHandler = new Handler();
    Runnable searchRunnable;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View root = inflater.inflate(R.layout.fragment_carian, container, false);
        db = FirebaseFirestore.getInstance();

        allProdRec = root.findViewById(R.id.allprod_rec);
        allProdRec.setLayoutManager(new GridLayoutManager(getActivity(), 2)); // Set span count to 2
        int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.recycler_item_spacing); // define this in dimens.xml
        allProdRec.addItemDecoration(new GridSpacingItemDecoration(2, spacingInPixels, true)); // assuming 2 columns

        modelProdukList = new ArrayList<>();
        allProductsAdapter = new AllProductsAdapter(getActivity(), modelProdukList);
        allProdRec.setAdapter(allProductsAdapter);

        // Create AlertDialog
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setCancelable(false);
        builder.setView(R.layout.progress_layout);
        dialog = builder.create();

        searchBox = root.findViewById(R.id.search_box);

        // Initialize category buttons and set their click listeners
        Button btnPencuci = root.findViewById(R.id.btn_pencuci);
        Button btnPelembap = root.findViewById(R.id.btn_pelembap);
        Button btnPelindungSuria = root.findViewById(R.id.btn_pelindung_suria);
        Button btnRawatan = root.findViewById(R.id.btn_rawatan);
        Button btnPengelupasan = root.findViewById(R.id.btn_pengelupasan);
        btnSemuaProduk = root.findViewById(R.id.btn_semuaproduk);

        btnPencuci.setOnClickListener(v -> onCategoryClicked(btnPencuci, "Pencuci"));
        btnPelembap.setOnClickListener(v -> onCategoryClicked(btnPelembap, "Pelembap"));
        btnPelindungSuria.setOnClickListener(v -> onCategoryClicked(btnPelindungSuria, "Pelindung Suria"));
        btnRawatan.setOnClickListener(v -> onCategoryClicked(btnRawatan, "Rawatan"));
        btnPengelupasan.setOnClickListener(v -> onCategoryClicked(btnPengelupasan, "Pengelupasan"));
        btnSemuaProduk.setOnClickListener(v -> onCategoryClicked(btnSemuaProduk, null));
        btnSemuaProduk.performClick();

        // Initialize the filter button and set its click listener
        btnFilter = root.findViewById(R.id.btn_filter);
        btnFilter.setOnClickListener(v -> showFilterDialog());

        // Set up the search box to filter products based on the input text
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                searchRunnable = () -> fetchProducts(null, null, null, null, null, charSequence.toString());
                searchHandler.postDelayed(searchRunnable, 800);
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });

        // Fetch all products initially
        fetchProducts(null, null, null, null, null, null);

        return root;
    }

    // Handles the click event for category buttons
    private void onCategoryClicked(Button clickedButton, String category) {
        // Change the background color of the last clicked button back to purple
        if (lastClickedButton != null) {
            lastClickedButton.setBackgroundTintList(getResources().getColorStateList(R.color.purple));
        }
        // Change the background color of the clicked button to dark purple
        clickedButton.setBackgroundTintList(getResources().getColorStateList(R.color.dark_purple));

        // Update the last clicked button reference
        lastClickedButton = clickedButton;

        // Fetch products based on the selected category
        fetchProducts(category, null, null, null, null, searchBox.getText().toString());
    }

    // Fetches products from Firestore based on the provided filters
    private void fetchProducts(String jenisProduk, String jenama, String jenisKulit, Double minPrice, Double maxPrice, String searchQuery) {
        dialog.show();
        Log.d("fetchProducts", "Fetching products with filters - jenisProduk: " + jenisProduk + ", jenama: " + jenama + ", jenisKulit: " + jenisKulit + ", minPrice: " + minPrice + ", maxPrice: " + maxPrice + ", searchQuery: " + searchQuery);
        Task<QuerySnapshot> task = db.collection("SemuaProduk").get();

        task.addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    modelProdukList.clear();
                    Set<String> productIds = new HashSet<>();
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        ModelProduk modelProduk = document.toObject(ModelProduk.class);
                        if (shouldIncludeProduct(modelProduk, jenisProduk, jenama, jenisKulit, minPrice, maxPrice, searchQuery)) {
                            if (productIds.add(modelProduk.getProduk_id())) {
                                modelProdukList.add(modelProduk);
                            }
                        }
                    }
                    Log.d("fetchProducts", "Products fetched: " + modelProdukList.size());
                    allProductsAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(getActivity(), "Ralat: " + task.getException(), Toast.LENGTH_SHORT).show();
                }
                dialog.dismiss();
            }
        });
    }

    // Determines if a product should be included based on the filters
    private boolean shouldIncludeProduct(ModelProduk product, String jenisProduk, String jenama, String jenisKulit, Double minPrice, Double maxPrice, String searchQuery) {
        boolean matchesJenisProduk = (jenisProduk == null || (product.getJenis_produk() != null && product.getJenis_produk().equals(jenisProduk)));
        boolean matchesJenama = (jenama == null || (product.getJenama() != null && product.getJenama().equals(jenama)));
        boolean matchesJenisKulit = (jenisKulit == null || containsAnyKeywordJenisKulit(product.getJenis_kulit(), jenisKulit));
        boolean matchesPrice = true;
        boolean matchesSearchQuery = (searchQuery == null || containsAnyKeyword(product, searchQuery.toLowerCase()));

        try {
            // Log the price string before parsing
            Log.d("shouldIncludeProduct", "Price string: " + product.getHarga_produk());

            // Parse the price, removing commas if necessary
            double harga = Double.parseDouble(product.getHarga_produk().replace(",", ""));

            // Log the parsed price
            Log.d("shouldIncludeProduct", "Parsed price: " + harga);

            matchesPrice = (minPrice == null || harga >= minPrice) && (maxPrice == null || harga <= maxPrice);
        } catch (NumberFormatException e) {
            // Log the exception
            Log.e("shouldIncludeProduct", "Failed to parse price: " + product.getHarga_produk(), e);
            matchesPrice = false;
        }

        Log.d("shouldIncludeProduct", "Product: " + product.getNama_produk() +
                " | matchesJenisProduk: " + matchesJenisProduk +
                " | matchesJenama: " + matchesJenama +
                " | matchesJenisKulit: " + matchesJenisKulit +
                " | matchesPrice: " + matchesPrice +
                " | matchesSearchQuery: " + matchesSearchQuery);

        return (jenisProduk == null || matchesJenisProduk) &&
                (jenama == null || matchesJenama) &&
                (jenisKulit == null || matchesJenisKulit) &&
                matchesPrice &&
                matchesSearchQuery;
    }

    // Checks if the product contains any of the search keywords
    private boolean containsAnyKeyword(ModelProduk product, String filter) {
        if (filter == null) {
            return false;
        }
        return (product.getNama_produk() != null && product.getNama_produk().toLowerCase().contains(filter)) ||
                (product.getJenis_produk() != null && product.getJenis_produk().toLowerCase().contains(filter)) ||
                (product.getJenama() != null && product.getJenama().toLowerCase().contains(filter)) ||
                (product.getJenis_kulit() != null && product.getJenis_kulit().toLowerCase().contains(filter)) ||
                (product.getDeskripsi() != null && product.getDeskripsi().toLowerCase().contains(filter));
    }

    // Checks if the product's skin type matches any of the provided keywords
    private boolean containsAnyKeywordJenisKulit(String productJenisKulit, String filterJenisKulit) {
        if (productJenisKulit == null || filterJenisKulit == null) {
            return false;
        }
        String[] keywords = filterJenisKulit.split(",");
        for (String keyword : keywords) {
            if (productJenisKulit.contains(keyword.trim())) {
                return true;
            }
        }
        return false;
    }

    private void showFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        View view = getLayoutInflater().inflate(R.layout.dialog_filter, null);

        Spinner spinnerCategory = view.findViewById(R.id.spinner_jenis_produk);
        Spinner spinnerBrand = view.findViewById(R.id.spinner_jenama);
        Spinner spinnerSkinType = view.findViewById(R.id.spinner_jenis_kulit);
        EditText etMinPrice = view.findViewById(R.id.edit_min_price);
        EditText etMaxPrice = view.findViewById(R.id.edit_max_price);
        Button btnApplyFilters = view.findViewById(R.id.btn_applyfilter);

        // Set up spinners with values
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(getActivity(),
                android.R.layout.simple_spinner_item, new String[]{"Sila pilih", "Pencuci", "Rawatan", "Toner", "Pelindung Suria", "Pengelupasan", "Pelembap"});
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        ArrayAdapter<String> brandAdapter = new ArrayAdapter<>(getActivity(),
                android.R.layout.simple_spinner_item, new String[]{"Sila pilih", "Kayman"});
        brandAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBrand.setAdapter(brandAdapter);

        ArrayAdapter<String> skinTypeAdapter = new ArrayAdapter<>(getActivity(),
                android.R.layout.simple_spinner_item, new String[]{"Sila pilih", "Semua jenis kulit", "Berjerawat", "Berminyak"});
        skinTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSkinType.setAdapter(skinTypeAdapter);

        builder.setView(view);
        AlertDialog dialog = builder.create();
        dialog.show();

        btnApplyFilters.setOnClickListener(v -> {
            String selectedCategory = spinnerCategory.getSelectedItem().toString();
            String selectedBrand = spinnerBrand.getSelectedItem().toString();
            String selectedSkinType = spinnerSkinType.getSelectedItem().toString();
            Double minPrice = etMinPrice.getText().toString().isEmpty() ? null : Double.parseDouble(etMinPrice.getText().toString());
            Double maxPrice = etMaxPrice.getText().toString().isEmpty() ? null : Double.parseDouble(etMaxPrice.getText().toString());

            fetchProducts(selectedCategory.equals("Sila pilih") ? null : selectedCategory,
                    selectedBrand.equals("Sila pilih") ? null : selectedBrand,
                    selectedSkinType.equals("Sila pilih") ? null : selectedSkinType,
                    minPrice, maxPrice, searchBox.getText().toString());

            btnSemuaProduk.setBackgroundTintList(getResources().getColorStateList(R.color.purple));

            if (lastClickedButton != null && lastClickedButton != btnSemuaProduk) {
                lastClickedButton.setBackgroundTintList(getResources().getColorStateList(R.color.purple));
                lastClickedButton = null;
            }
            dialog.dismiss();
        });
    }
}
