package com.example.gloweeskin_a188816.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.Toast;

import com.example.gloweeskin_a188816.R;
import com.example.gloweeskin_a188816.databinding.ActivityMainBinding;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        replaceFragment(new MaklumatFragment());

        binding.bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            switch (item.getItemId()) {
                case R.id.menu_maklumat:
                    replaceFragment(new MaklumatFragment());
                    break;
                case R.id.menu_carian:
                    replaceFragment(new CarianProdukFragment());
                    break;
                case R.id.menu_pemantau_produk:
                    replaceFragment(new PemantauFragment());
                    break;
            }
            return true;
        });

        Toolbar toolbar = findViewById(R.id.toolbar_main);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Glowee Skin");
    }

    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frameLayout, fragment);
        fragmentTransaction.addToBackStack(null); // Add this line to add the fragment to the back stack
        fragmentTransaction.commit();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.toolbar_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.menu_logout:
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(getApplicationContext(), LogMasuk.class);
                startActivity(intent);
                finish();
                Toast.makeText(this, "Log keluar berjaya.", Toast.LENGTH_SHORT).show();
                break;

            case R.id.menu_kegemaran:
                Intent intentKegemaran = new Intent(getApplicationContext(), ProdukKegemaran.class);
                startActivity(intentKegemaran);
                break;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        if (fragmentManager.getBackStackEntryCount() > 1) {
            fragmentManager.popBackStack();
        } else {
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Logic to restore the correct fragment based on bottom navigation selection
        int selectedItemId = binding.bottomNavigationView.getSelectedItemId();
        switch (selectedItemId) {
            case R.id.menu_maklumat:
                replaceFragment(new MaklumatFragment());
                break;
            case R.id.menu_carian:
                replaceFragment(new CarianProdukFragment());
                break;
            case R.id.menu_pemantau_produk:
                replaceFragment(new PemantauFragment());
                break;
        }
    }
}
