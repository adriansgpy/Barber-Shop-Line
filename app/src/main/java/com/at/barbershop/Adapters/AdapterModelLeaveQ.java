package com.at.barbershop.Adapters;

import static android.app.ProgressDialog.show;
import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.Models.ItemBarberVQ;
import com.at.barbershop.Models.Model;
import com.at.barbershop.Models.SimpleWeekdayModel;
import com.at.barbershop.R;
import com.at.barbershop.VH.LeaveQueueVH;
import com.at.barbershop.VH.simpleWorkdayVH;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;

import java.util.ArrayList;

public class AdapterModelLeaveQ extends RecyclerView.Adapter<LeaveQueueVH>{

    private OnQueueEmptyListener listener;
    private OnClientRemoved listenerC;

    private Context c;
    private ArrayList<Model> daysOfWeek;
    public interface OnQueueEmptyListener {
        void onQueueEmpty();
    }

    public void setListener(OnQueueEmptyListener listener) {
        this.listener = listener;
    }

    public AdapterModelLeaveQ(Context c, ArrayList<Model> daysOfWeek) {

        this.c = c;
        this.daysOfWeek = daysOfWeek;

    }
    public interface OnClientRemoved {
        void onClientRemoved();
    }

    public void setListenerClient(OnClientRemoved listener) {
        this.listenerC = listener;
    }

    @NonNull
    @Override
    public LeaveQueueVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new LeaveQueueVH(LayoutInflater.from(c).inflate(R.layout.leave_q_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull LeaveQueueVH holder, int position) {
        Model m = daysOfWeek.get(holder.getAdapterPosition());
        holder.number.setText("Cliente n°" + m.getId());

        holder.delete.setOnClickListener(View -> {

            finalizeService(m, holder.getAdapterPosition());

        });
    }

    private void finalizeService(Model item, int pos) {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        String pushID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("pushId", "");
        String userID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("id", "");

        DatabaseReference barberRef = database.getReference("Users").child("Barber")
                .child(pushID).child(userID);

        barberRef.child("queue").child(String.valueOf(item.getId())).removeValue().addOnCompleteListener(task -> {
            barberRef.child("queueCount").runTransaction(new Transaction.Handler() {
                @NonNull
                @Override
                public Transaction.Result doTransaction(@NonNull MutableData mutableData) {
                    Long count = mutableData.getValue(Long.class);
                    if (count == null) {
                        return Transaction.success(mutableData);
                    }
                    mutableData.setValue(count - 1);
                    return Transaction.success(mutableData);
                }

                @Override
                public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                    if (committed) {

                        FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(c.getSharedPreferences("INFO", MODE_PRIVATE).getString("pushId", ""))
                                .child(c.getSharedPreferences("INFO", MODE_PRIVATE).getString("id", "")).child("leave").child(item.getId()).removeValue()
                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {
                                        if (task.isSuccessful()) {

                                            daysOfWeek.remove(pos);
                                            notifyItemRemoved(pos);

                                            listenerC.onClientRemoved();

                                            if (daysOfWeek.isEmpty()) {

                                                Toast.makeText(c, "Não há mais clientes na fila.", Toast.LENGTH_SHORT).show();
                                                listener.onQueueEmpty();

                                            } else {
                                                Toast.makeText(c, "Cliente removido com sucesso!", Toast.LENGTH_SHORT).show();
                                            }
                                        } else {
                                            Toast.makeText(c, "Erro ao remover cliente da lista de saída.", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                });

                        Toast.makeText(c, "Atendimento finalizado com sucesso!", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.e("Transaction", "Erro ao atualizar a contagem: " + error.getMessage());
                    }
                }
            });
        });
    }



    @Override
    public int getItemCount() {
        return daysOfWeek.size();
    }
}
