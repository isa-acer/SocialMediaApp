package com.isaacer.acersosyalmedya

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.Navigation
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.isaacer.acersosyalmedya.databinding.FragmentKullaniciGirisiBinding
//🔹 1. Fragment Lifecycle
//
//Fragment’in yaşam döngüsünde önemli birkaç aşama var:
//
//onCreate() → Fragment oluşturuluyor, ama henüz view yok.
//
//onCreateView() → Fragment’in XML layout’u inflate ediliyor, yani view nesneleri oluşturuluyor ama tam hazır değil.
//
//onViewCreated() → Tüm view’lar hazır ve kullanılabilir hâle geliyor.
//
//onStart() / onResume() → Fragment kullanıcıya görünür ve etkileşim başlayabilir.


class KullaniciGirisi : Fragment() {
    private var _binding: FragmentKullaniciGirisiBinding? = null
    // This property is only valid between onCreateView and
// onDestroyView.
    private val binding get() = _binding!!
    private  lateinit var auth:FirebaseAuth//auth" adında, FirebaseAuth türünde, gizli bir değişken oluştur, ama şimdi değil sonra başlat!
    //Yani bellekte yer ayrıldı ama henüz nesne yok.

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = Firebase.auth  // ve bu değişkeni başlatacam
         //İşte burada o değişkeni gerçek Firebase Authentication nesnesiyle dolduruyorsun.
         // Firebase.auth dediğinde Firebase kütüphanesinin sana sunduğu oturum açma/kapama, kullanıcı bilgilerini yönetme servisinin hazır bir örneğini alıyorsun.
        //onCreate içine yazma sebebin:
        //
        //Android’de Activity açıldığında ilk çalışan fonksiyon onCreate’tir.
        //
        //Sen de diorsun ki: “Benim auth değişkenim, bu Activity açılır açılmaz hazır olsun.”
        //
        //Yani “Uygulama açıldığında kimlik doğrulama sistemine bağlan” mantığı.

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentKullaniciGirisiBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.kayT.setOnClickListener { kayitol(it) }
        binding.giris.setOnClickListener { girisyap(it) }



       /* val guncelkullanici=auth.currentUser
        if(guncelkullanici!=null){
            // kullanıcı daha önceden giriş yapmış demek
            val action= KullaniciGirisiDirections.actionKullaniciGirisiToFeedFragment()
            Navigation.findNavController(view).navigate(action)
        }*/

    }




    fun kayitol(view:View){

        val kullanicininemaili=binding.email.text.toString()
        val kullanicininsifresi=binding.password.text.toString()



        if(kullanicininemaili.isNotEmpty()&&kullanicininsifresi.isNotEmpty()){

            auth.createUserWithEmailAndPassword(kullanicininemaili,kullanicininsifresi).addOnCompleteListener { task->
                if(task.isSuccessful){
                    // kullanici oluşturuldu.

                    val action=KullaniciGirisiDirections.actionKullaniciGirisiToFeedFragment()
                    Navigation.findNavController(view).navigate(action)
                }
                // adam belki emailini şifresini yanlış yazdı  bunun için hata almam dinleyicisini ekledim.bu hata mesajını tost ile gösterelim.

            }.addOnFailureListener { exception->
                // sunucu bize bir mesaj gönderecek işte bu email formatında değil şifre çok kısa gibi gibi.
                Toast.makeText(requireContext(),exception.localizedMessage,Toast.LENGTH_LONG).show()
            }
        }


    }

    fun girisyap(view:View){

        val kullanicininemaili=binding.email.text.toString()
        val kullanicininsifresi=binding.password.text.toString()

        if(kullanicininemaili.isNotEmpty()&&kullanicininsifresi.isNotEmpty()){
            auth.signInWithEmailAndPassword(kullanicininemaili,kullanicininsifresi).addOnSuccessListener {
                val action=KullaniciGirisiDirections.actionKullaniciGirisiToFeedFragment()
                Navigation.findNavController(view).navigate(action)
            }.addOnFailureListener { exception->
                Toast.makeText(requireContext(),exception.localizedMessage,Toast.LENGTH_LONG).show()
            }
        }


        }




    }









