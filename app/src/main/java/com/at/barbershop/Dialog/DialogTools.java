package com.at.barbershop.Dialog;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.at.barbershop.Activities.Barber.QrCodeActivity;
import com.at.barbershop.R;

public class DialogTools extends DialogFragment {

    private Button share, info, bug, staticClient, qrCode;

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null) {
            WindowManager.LayoutParams params = getDialog().getWindow().getAttributes();
            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            getDialog().getWindow().setAttributes(params);
        }
    }

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_tools, null);

        share = view.findViewById(R.id.share);
        info = view.findViewById(R.id.ask_support);
        bug = view.findViewById(R.id.report_bug);
        staticClient = view.findViewById(R.id.add_static_client);
        qrCode = view.findViewById(R.id.qrcode);


        share.setOnClickListener(View->{

            shareApp(this.getView());

        });

        staticClient.setOnClickListener(View->{

            DialogAddStaticClient add = new DialogAddStaticClient();
            add.show(getChildFragmentManager() , "");

        });

        bug.setOnClickListener(View->{

            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
            builder.setTitle("Atenção");
            builder.setMessage("Você será redirecionado para o aplicativo Whatsapp para reportar o problema e receber suporte, você deseja continuar?");
            builder.setPositiveButton("Sim", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    sendWhatsAppMessage("5541936182921", "Barber Shop Line\n\nOlá, estou utilizando o app e encontrei o seguinte problema:\n");

                }
            });
            builder.setNegativeButton("Não", null);
            builder.create();
            builder.show();

        });

        qrCode.setOnClickListener(View->{

            getActivity().finish();
            startActivity(new Intent(getActivity(), QrCodeActivity.class));

        });

        info.setOnClickListener(View->{

            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
            builder.setTitle("Atenção");
            builder.setMessage("Você será redirecionado para o aplicativo Whatsapp para receber suporte, você deseja continuar?");
            builder.setPositiveButton("Sim", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    sendWhatsAppMessage("5541936182921", "Barber Shop Line\n\nOlá, estou utilizando o app e tenho a seguinte dúvida:\n");

                }
            });
            builder.setNegativeButton("Não", null);
            builder.create();
            builder.show();

        });



        return view;

    }

    private void sendWhatsAppMessage(String phoneNumber, String message) {
        String url = "https://api.whatsapp.com/send?phone=" + phoneNumber + "&text=" + Uri.encode(message);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(url));
        startActivity(intent);
    }


    private void shareApp(View view) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Baixe já Barber Shop Line na Play Store!");
        intent.putExtra(Intent.EXTRA_TEXT, "Ola! Este aplicativo GRÁTIS contém ferramentas para ajudar controlar a fila de espera da sua barbearia\nhttps://play.google.com/store/apps/details?id=com.at.barbershop");
        startActivity(Intent.createChooser(intent, "Compartilhar usando..."));
    }

}
