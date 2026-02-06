package com.example.minotaur.ui.profile;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.minotaur.R;

import java.util.List;

public class AssetAdapter extends RecyclerView.Adapter<AssetAdapter.AssetViewHolder> {

    private List<AssetModel> assetList;

    public AssetAdapter(List<AssetModel> assetList) {
        this.assetList = assetList;
    }

    @NonNull
    @Override
    public AssetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_asset, parent, false);
        return new AssetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AssetViewHolder holder, int position) {
        AssetModel asset = assetList.get(position);
        holder.icon.setImageResource(asset.getIcon());
        holder.name.setText(asset.getName());
        holder.symbol.setText(asset.getSymbol());
        holder.price.setText(asset.getPrice());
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
