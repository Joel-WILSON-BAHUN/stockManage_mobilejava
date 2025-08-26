package com.example.stockmanager;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stockmanager.R;
import com.example.stockmanager.models.StockMovement;
import com.example.stockmanager.utils.DateUtils;

import java.util.List;

public class StockMovementAdapter extends RecyclerView.Adapter<StockMovementAdapter.MovementViewHolder> {
    private List<StockMovement> movements;

    public StockMovementAdapter(List<StockMovement> movements) {
        this.movements = movements;
    }

    @NonNull
    @Override
    public MovementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_stock_movement, parent, false);
        return new MovementViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovementViewHolder holder, int position) {
        StockMovement movement = movements.get(position);
        holder.bind(movement);
    }

    @Override
    public int getItemCount() {
        return movements.size();
    }

    class MovementViewHolder extends RecyclerView.ViewHolder {
        private ImageView imageViewMovementType;
        private TextView textViewDescription;
        private TextView textViewQuantity;
        private TextView textViewDate;

        public MovementViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewMovementType = itemView.findViewById(R.id.imageViewMovementType);
            textViewDescription = itemView.findViewById(R.id.textViewDescription);
            textViewQuantity = itemView.findViewById(R.id.textViewQuantity);
            textViewDate = itemView.findViewById(R.id.textViewDate);
        }

        public void bind(StockMovement movement) {
            textViewDescription.setText(movement.getDescription());
            textViewDate.setText(DateUtils.formatDateTime(movement.getCreatedAt()));

            if (movement.getType() == StockMovement.MovementType.ENTRY) {
                imageViewMovementType.setImageResource(R.drawable.ic_arrow_upward);
                imageViewMovementType.setColorFilter(itemView.getContext().getColor(R.color.green));
                textViewQuantity.setText("+" + movement.getQuantity() + " unités");
                textViewQuantity.setTextColor(itemView.getContext().getColor(R.color.green));
            } else {
                imageViewMovementType.setImageResource(R.drawable.ic_arrow_downward);
                imageViewMovementType.setColorFilter(itemView.getContext().getColor(R.color.red));
                textViewQuantity.setText("-" + movement.getQuantity() + " unités");
                textViewQuantity.setTextColor(itemView.getContext().getColor(R.color.red));
            }
        }
    }
}
