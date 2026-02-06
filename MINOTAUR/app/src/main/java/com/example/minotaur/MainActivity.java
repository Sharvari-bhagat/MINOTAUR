package com.example.minotaur;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.minotaur.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inflate the view binding layout
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set toolbar as support action bar
        setSupportActionBar(binding.appBarMain.toolbar);

        // Floating Action Button click listener with Snackbar
        binding.appBarMain.fab.setOnClickListener(view ->
                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                        .setAction("Action", null)
                        .setAnchorView(R.id.fab)
                        .show()
        );

        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;

        // Configure top-level destinations (fragments)
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home,
                R.id.nav_signup,
                R.id.nav_login,
                R.id.nav_profile,
                R.id.nav_stockList
        )
                .setOpenableLayout(drawer)
                .build();

        // Find NavController from the NavHostFragment in the layout
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);

        // Link ActionBar with NavController
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        // Handle redirect from EditProfileActivity
        if (getIntent() != null && "profile".equals(getIntent().getStringExtra("openFragment"))) {
            navController.navigate(R.id.nav_profile);
        }

        // Handle menu clicks
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_calculater) {
                //  Open CalculatorActivity
                Intent intent = new Intent(MainActivity.this, CalculatorActivity.class);
                startActivity(intent);
                drawer.closeDrawers();
                return true;
            } else if (id == R.id.nav_stockchart) {
                //  Open StockActivity
                Intent intent = new Intent(MainActivity.this, StockActivity.class);
                startActivity(intent);
                drawer.closeDrawers();
                return true;
            } else {
                //  Let NavigationUI handle other menu items
                boolean handled = NavigationUI.onNavDestinationSelected(item, navController);
                drawer.closeDrawers();
                return handled || super.onOptionsItemSelected(item);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the app bar menu if any
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}
