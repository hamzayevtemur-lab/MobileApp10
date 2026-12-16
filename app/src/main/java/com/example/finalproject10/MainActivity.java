package com.example.finalproject10;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.finalproject10.ui.HomeFragment;
import com.example.finalproject10.ui.PersonalCenterFragment;
import com.example.finalproject10.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Task & Goal Manager - " + sessionManager.getUsername());
        }

        bottomNavigationView = findViewById(R.id.bottomNavigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                loadFragment(new HomeFragment(), false);
                return true;
            } else if (itemId == R.id.nav_personal_center) {
                loadFragment(new PersonalCenterFragment(), false);
                return true;
            }
            return false;
        });

        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment(), true);
        }
    }

    private void loadFragment(Fragment fragment, boolean isAppInit) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        if (isAppInit) {
            fragmentTransaction.add(R.id.fragmentContainer, fragment);
        } else {
            fragmentTransaction.replace(R.id.fragmentContainer, fragment);
        }
        fragmentTransaction.commit();
    }
}
