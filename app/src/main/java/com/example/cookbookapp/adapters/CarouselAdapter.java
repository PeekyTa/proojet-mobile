package com.example.cookbookapp.adapters;

import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cookbookapp.R;
import java.util.ArrayList;
import java.util.List;

public class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.ViewHolder> {

    private List<String> images;

    public CarouselAdapter(String mainImage) {
        images = new ArrayList<>();
        if (!TextUtils.isEmpty(mainImage)) {
            images.add(mainImage);
            // Add some duplicates for demo purposes if it's a carousel
            images.add(mainImage);
            images.add(mainImage);
        } else {
            // Placeholder images
            images.add("");
            images.add("");
            images.add("");
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carousel, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String uriStr = images.get(position);
        if (!TextUtils.isEmpty(uriStr)) {
            try {
                holder.imageView.setImageURI(Uri.parse(uriStr));
            } catch (Exception e) {
                holder.imageView.setImageResource(R.drawable.ic_food_placeholder);
            }
        } else {
            holder.imageView.setImageResource(R.drawable.ic_food_placeholder);
        }
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
        }
    }
}
