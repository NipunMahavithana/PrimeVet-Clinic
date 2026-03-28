package me.nipun.primevetclinic.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import me.nipun.primevetclinic.R;
import me.nipun.primevetclinic.model.Pet;

public class HomePetsAdapter extends RecyclerView.Adapter<HomePetsAdapter.ViewHolder>{

    private List<Pet> petList;

    public HomePetsAdapter(List<Pet> petList) {
        this.petList = petList;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_home_pets, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pet pet = petList.get(position);
        holder.petName.setText(pet.getPet_name());
        holder.petImage.setImageResource(R.drawable.dog);
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView petImage;
        TextView petName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            petImage = itemView.findViewById(R.id.home_pet_image);
            petName = itemView.findViewById(R.id.home_pet_name);
        }
    }

    @Override
    public int getItemCount() {
        return petList.size();
    }

}
