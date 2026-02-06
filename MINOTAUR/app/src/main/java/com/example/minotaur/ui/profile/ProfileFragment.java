package com.example.minotaur.ui.profile;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.*;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.minotaur.R;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;

public class ProfileFragment extends Fragment {

    private RecyclerView rvAssets;
    private AssetAdapter assetAdapter;
    private List<AssetModel> assetList;

    private TextView tvUsername, tvWalletBalance, tvTagline, tvPhone, tvLinks;
    private LinearLayout historyLayout;
    private ImageView userAvatar;
    private LineChart lineChart;

    private static final int EDIT_PROFILE_REQUEST = 1001;
    private static final String PREF_WALLET = "wallet_balance";

    // Avatars
    private int[] avatarImages = {R.drawable.man, R.drawable.women};
    private int currentAvatarIndex = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Enable menu for this fragment
        setHasOptionsMenu(true);

        // Bind views
        rvAssets = view.findViewById(R.id.rvAssets);
        tvUsername = view.findViewById(R.id.tv_username);
        tvWalletBalance = view.findViewById(R.id.tvPortfolioValue);
        tvTagline = view.findViewById(R.id.tv_tagline);
        tvPhone = view.findViewById(R.id.tv_phone);
        tvLinks = view.findViewById(R.id.tv_links);
        historyLayout = view.findViewById(R.id.layout_history);
        userAvatar = view.findViewById(R.id.profileImage);
        lineChart = view.findViewById(R.id.lineChart);

        // RecyclerView setup
        LinearLayoutManager layoutManager =
                new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
        rvAssets.setLayoutManager(layoutManager);

        assetList = new ArrayList<>();
        assetAdapter = new AssetAdapter(assetList);
        rvAssets.setAdapter(assetAdapter);

        // Load everything locally
        loadProfile();
        loadAssets();
        loadHistory();
        loadAvatar();
        setupLineChart(); // render graph

        // Avatar toggle on click
        userAvatar.setOnClickListener(v -> toggleAvatar());

        return view;
    }

    // ---------------- MENU ----------------
    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        menu.clear();
        inflater.inflate(R.menu.main, menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_update_profile) {
            Intent intent = new Intent(requireContext(), EditProfileActivity.class);
            startActivityForResult(intent, EDIT_PROFILE_REQUEST);
            return true;
        } else if (id == R.id.action_logout) {
            SharedPreferences prefs = requireActivity().getSharedPreferences("profile_local", Context.MODE_PRIVATE);
            prefs.edit().clear().apply();
            tvUsername.setText("Hello, User ");
            tvTagline.setText("");
            tvPhone.setText("");
            tvLinks.setText("");
            saveWallet(0.0);
            tvWalletBalance.setText("₦0.00");
            showToast("Logged out successfully");
            return true;
        } else if (id == R.id.action_delete_account) {
            SharedPreferences prefs = requireActivity().getSharedPreferences("profile_local", Context.MODE_PRIVATE);
            prefs.edit().clear().apply();
            SharedPreferences historyPrefs = requireActivity().getSharedPreferences("history", Context.MODE_PRIVATE);
            historyPrefs.edit().clear().apply();
            tvUsername.setText("Account Deleted");
            tvTagline.setText("");
            tvPhone.setText("");
            tvLinks.setText("");
            assetList.clear();
            assetAdapter.notifyDataSetChanged();
            historyLayout.removeAllViews();
            saveWallet(0.0);
            tvWalletBalance.setText("₦0.00");
            showToast("Your account has been closed.");
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    // --------------------------------------

    // Load profile
    private void loadProfile() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("profile_local", Context.MODE_PRIVATE);

        String name = prefs.getString("name", "User");
        String tagline = prefs.getString("tagline", "");
        String phone = prefs.getString("phone", "");
        String links = prefs.getString("links", "");

        double wallet = getWallet();

        tvUsername.setText("Hello, " + name + " ");
        tvWalletBalance.setText("₦" + String.format("%,.2f", wallet));
        tvTagline.setText(tagline);
        tvPhone.setText(phone);
        tvLinks.setText(links);
    }

    // Load assets
    private void loadAssets() {
        assetList.clear();
        SharedPreferences prefs = requireActivity().getSharedPreferences("history", Context.MODE_PRIVATE);
        String json = prefs.getString("stock_history", "[]");

        double wallet = 0.0;

        try {
            JSONArray arr = new JSONArray(json);
            Set<String> ownedSymbols = new HashSet<>();
            List<AssetModel> tempAssets = new ArrayList<>();

            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                String action = obj.optString("action");
                String name = obj.optString("name");
                String symbol = obj.optString("symbol");
                double price = obj.optDouble("price", 0.0);
                int qty = obj.optInt("quantity", 1);

                if ("Buy".equalsIgnoreCase(action)) {
                    ownedSymbols.add(symbol);
                    tempAssets.add(new AssetModel(name, symbol, "$" + price, R.drawable.ic_btc));
                    wallet -= price * qty;
                } else if ("Sell".equalsIgnoreCase(action)) {
                    ownedSymbols.remove(symbol);
                    wallet += price * qty;
                }
            }

            for (AssetModel asset : tempAssets) {
                if (ownedSymbols.contains(asset.symbol)) {
                    assetList.add(asset);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        saveWallet(wallet);
        tvWalletBalance.setText("₦" + String.format("%,.2f", wallet));
        assetAdapter.notifyDataSetChanged();
    }

    // Load history
    private void loadHistory() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("history", Context.MODE_PRIVATE);
        String json = prefs.getString("stock_history", "[]");

        try {
            JSONArray arr = new JSONArray(json);
            historyLayout.removeAllViews();

            for (int i = arr.length() - 1; i >= 0; i--) {
                JSONObject obj = arr.getJSONObject(i);
                String action = obj.optString("action");
                String name = obj.optString("name");
                String symbol = obj.optString("symbol");
                String price = obj.optString("price");
                String qty = obj.optString("quantity", "1");
                String payment = obj.optString("payment", "Wallet");

                TextView tv = new TextView(requireContext());
                tv.setText(action + " " + qty + " x " + name + " (" + symbol + ") at $" + price + " [" + payment + "]");
                tv.setPadding(8, 8, 8, 8);

                historyLayout.addView(tv);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Avatar handling
    private void loadAvatar() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("profile_local", Context.MODE_PRIVATE);
        currentAvatarIndex = prefs.getInt("avatar_index", 0);
        userAvatar.setImageResource(avatarImages[currentAvatarIndex]);
    }

    private void toggleAvatar() {
        currentAvatarIndex = (currentAvatarIndex + 1) % avatarImages.length;
        userAvatar.setImageResource(avatarImages[currentAvatarIndex]);

        SharedPreferences prefs = requireActivity().getSharedPreferences("profile_local", Context.MODE_PRIVATE);
        prefs.edit().putInt("avatar_index", currentAvatarIndex).apply();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfile();
        loadAssets();
        loadHistory();
        loadAvatar();
        setupLineChart(); // refresh graph on resume
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == EDIT_PROFILE_REQUEST && resultCode == getActivity().RESULT_OK && data != null) {
            String updatedName = data.getStringExtra("updated_name");
            if (updatedName != null && !updatedName.trim().isEmpty()) {
                tvUsername.setText("Hello, " + updatedName + " 👋");
            }
        }
    }

    private void showToast(String msg) {
        android.widget.Toast.makeText(requireContext(), msg, android.widget.Toast.LENGTH_SHORT).show();
    }

    // ---------------- Wallet Helpers ----------------
    private double getWallet() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("profile_local", Context.MODE_PRIVATE);
        return Double.longBitsToDouble(
                prefs.getLong(PREF_WALLET, Double.doubleToLongBits(0.0))
        );
    }

    private void saveWallet(double value) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("profile_local", Context.MODE_PRIVATE);
        prefs.edit().putLong(PREF_WALLET, Double.doubleToLongBits(value)).apply();
    }

    // ---------------- Line Chart ----------------
    private void setupLineChart() {
        // Example static data - you can later replace with real wallet history
        List<Entry> entries = new ArrayList<>();
        entries.add(new Entry(1, 45));
        entries.add(new Entry(2, 52));
        entries.add(new Entry(3, 50));
        entries.add(new Entry(4, 58));
        entries.add(new Entry(5, 60));
        entries.add(new Entry(6, 67));

        LineDataSet dataSet = new LineDataSet(entries, "Portfolio");
        dataSet.setColor(getResources().getColor(R.color.purple_700));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(3f);
        dataSet.setCircleColor(getResources().getColor(R.color.purple_700));
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(getResources().getColor(R.color.purple_200));
        dataSet.setFillAlpha(100);

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);

        // X Axis
        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);

        // Y Axis
        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setDrawGridLines(false);
        lineChart.getAxisRight().setEnabled(false);

        lineChart.getDescription().setEnabled(false);
        lineChart.getLegend().setEnabled(false);

        lineChart.invalidate(); // refresh
    }

    // ==============================
    // Inner Model Class
    // ==============================
    static class AssetModel {
        String name;
        String symbol;
        String price;
        int icon;

        AssetModel(String name, String symbol, String price, int icon) {
            this.name = name;
            this.symbol = symbol;
            this.price = price;
            this.icon = icon;
        }
    }

    // ==============================
    // Inner Adapter Class
    // ==============================
    static class AssetAdapter extends RecyclerView.Adapter<AssetAdapter.AssetViewHolder> {

        private List<AssetModel> assetList;

        AssetAdapter(List<AssetModel> assetList) {
            this.assetList = assetList;
        }

        @NonNull
        @Override
        public AssetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_asset, parent, false);
            return new AssetViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull AssetViewHolder holder, int position) {
            AssetModel asset = assetList.get(position);
            holder.icon.setImageResource(asset.icon);
            holder.name.setText(asset.name);
            holder.symbol.setText(asset.symbol);
            holder.price.setText(asset.price);
        }

        @Override
        public int getItemCount() {
            return assetList.size();
        }

        static class AssetViewHolder extends RecyclerView.ViewHolder {
            ImageView icon;
            TextView name, symbol, price;

            AssetViewHolder(@NonNull View itemView) {
                super(itemView);
                icon = itemView.findViewById(R.id.assetIcon);
                name = itemView.findViewById(R.id.assetName);
                symbol = itemView.findViewById(R.id.assetSymbol);
                price = itemView.findViewById(R.id.assetPrice);
            }
        }
    }
}
