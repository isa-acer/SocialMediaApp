package com.isaacer.acersosyalmedya

import android.Manifest
import android.app.Activity.RESULT_OK
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.Navigation
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.UploadTask
import com.google.firebase.storage.storage
import com.isaacer.acersosyalmedya.databinding.FragmentFeedBinding
import com.isaacer.acersosyalmedya.databinding.FragmentYuklemeBinding
import java.util.UUID
import kotlin.uuid.Uuid


class YuklemeFragment : Fragment() {
    private var _binding: FragmentYuklemeBinding? = null
    // This property is only valid between onCreateView and
// onDestroyView.
    private val binding get() = _binding!!
    //Galeriye gitmek için kullanılacak  //Intent ile galeri açacak
    private lateinit var  activityResultLauncher: ActivityResultLauncher<Intent>//ben böyle bir değişken kullanıcam hala içi boş
    //İzin istemek için kullanılacak  //READ_MEDIA_IMAGES iznini isteyecek
    private lateinit var permissonLauncher: ActivityResultLauncher<String>//isteyceğimiz izinler string olacak

    //Seçilen resmin yolunu tutar    //Firebase'e yüklerken kullanırsın
    var secilengorsel: Uri?=null
    //Seçilen resmi ImageView'da göstermek için
    //Görsel olarak kullanıcıya gösterilir
    var secilenBitmap: Bitmap?=null
    /*Bu launcher'ları onCreate'de initialize etmen gerekecek
     İzin kontrolü kodları
     Galeri açma kodları*/
    private lateinit var auth: FirebaseAuth
    private lateinit var storage:FirebaseStorage
    private  lateinit var db:FirebaseFirestore


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth=Firebase.auth
        storage=Firebase.storage
        db=Firebase.firestore
        registerlaunchers()


    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentYuklemeBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.imageView.setOnClickListener { gorselsec(it) }
        binding.yKle.setOnClickListener { yukletıklandi(it) }
    }


    fun gorselsec(view:View){
  if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.TIRAMISU){
      //read media images
      if(ContextCompat.checkSelfPermission(requireContext(),
              Manifest.permission.READ_MEDIA_IMAGES)!= PackageManager.PERMISSION_GRANTED){
          //izin yok
          if(ActivityCompat.shouldShowRequestPermissionRationale(requireActivity(),Manifest.permission.READ_MEDIA_IMAGES)){
//izin antığını kullanıcaya göstermemiz lazım .
              Snackbar.make(view,"Galeriye gitmek için izin verin ", Snackbar.LENGTH_INDEFINITE).setAction("İZİNVER",View.OnClickListener {
                  //izin istememiz lazım
                  permissonLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
              }).show()
          }else{
              //izin istememiz lazım
              permissonLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
          }
      }else{
          //izin var
          //galeriye gitme kodunu yazıcaz
          val intentTogalery=Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
          activityResultLauncher.launch(intentTogalery)
      }

  }else{
        //read extarnol storage
      if(ContextCompat.checkSelfPermission(requireContext(),Manifest.permission.READ_EXTERNAL_STORAGE)!=PackageManager.PERMISSION_GRANTED){
          //izin yok
          if(ActivityCompat.shouldShowRequestPermissionRationale(requireActivity(),Manifest.permission.READ_EXTERNAL_STORAGE)){
              //izin antığını kullanıcaya göstermemiz lazım .
              Snackbar.make(view,"Galeriye gitmek için izin verin ",Snackbar.LENGTH_INDEFINITE).setAction("İZİNVER",View.OnClickListener {
                  //İZİN İSTEMEMİZ LAZIM
                  permissonLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
              }).show()
          }else{
              //izin istememiz lazım
              permissonLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)


          }
      }else{
          //izin var  galeriye gitme kodunu yazacaz
          val intentTogalery=Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
          activityResultLauncher.launch(intentTogalery)
      }
  }



    }



    private fun registerlaunchers(){
        activityResultLauncher=registerForActivityResult(ActivityResultContracts.StartActivityForResult()){
                result->
            if(result.resultCode== RESULT_OK){
                val  intentFromResult=result.data
                if(intentFromResult!=null){
                    secilengorsel= intentFromResult.data
                    try {
                        if(Build.VERSION.SDK_INT>=28){
                            val source= ImageDecoder.createSource(requireActivity().contentResolver,secilengorsel!!)
                            secilenBitmap= ImageDecoder.decodeBitmap(source)
                            binding.imageView.setImageBitmap(secilenBitmap)
                        }else{
                            secilenBitmap= MediaStore.Images.Media.getBitmap(requireActivity().contentResolver,secilengorsel)
                            binding.imageView.setImageBitmap(secilenBitmap)
                        }

                    }catch(e:Exception){
                        e.printStackTrace()
                }
            }
        }

    }

        permissonLauncher=registerForActivityResult(ActivityResultContracts.RequestPermission()){
                result->
            if(result){
                //izin verildl
                val intentTogalery=Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                activityResultLauncher.launch(intentTogalery)
            }else{
                //kullanıcı  izni redetti
                Toast.makeText(requireContext(),"izni redettiniz,izne ihtiyacınız var ", Toast.LENGTH_LONG).show()
            }
        }
    }









    fun yukletıklandi(view:View){

        val uuid=UUID.randomUUID()//   UUID javadan gelen
        val gorseladi="${uuid}.jpg"

        val reference=storage.reference
        val gorselreferansi=reference.child("images").child(gorseladi)

       // 👉 Bu, Firebase Storage içinde images/image.jpg dosyasının adresi (referansı).
       // Yani bir dosya işaretçisi gibi düşün.
        //📂 root
        // 📂 images
        // ┗ 🖼 image.jpg (işte buraya işaret ediyor)

        if(secilengorsel!=null){
            gorselreferansi.putFile(secilengorsel!!).addOnSuccessListener { uploadTask->
             //URL Yİ ALICAZ
                gorselreferansi.downloadUrl.addOnSuccessListener { uri->

                    if(auth.currentUser!=null){
                        val downloadurl=uri.toString()
                        println(downloadurl)
                        // güncel kullanici kimse onun emailin yüklücez.
                        //güncel kullanicinin emailini
                        //downloada url yi
                        //tarihi ve yorumu yüklücez.

                        // VERİ TABANINA KAYDETMEMİZ GEREKİYOR BU KIISMDAN SONRA .

                        val postMap= hashMapOf<String,Any>()//anahtarların hepsi String değerler ise string olur int date olur bunun için any dedik
                        postMap.put("downloadUrl",downloadurl)
                        postMap.put("email",auth.currentUser!!.email.toString())
                        postMap.put("comment",binding.yorumtext.text.toString())
                        postMap.put("date",Timestamp.now())

                        db.collection("posts").add(postMap).addOnSuccessListener { documentReference ->
                          //VERİ DATABASE YÜKLENMİŞ OLDU.
                             val action=YuklemeFragmentDirections.actionYuklemeFragmentToFeedFragment()
                            Navigation.findNavController(view).navigate(action)
                        }.addOnFailureListener { exception->
                            Toast.makeText(requireContext(),exception.localizedMessage,Toast.LENGTH_LONG).show()
                        }
                    }




                }


            }.addOnFailureListener { exception->
                Toast.makeText(requireContext(),exception.localizedMessage,Toast.LENGTH_LONG).show()
            }
        }




    }









    override fun onDestroyView() {
        super.onDestroyView()
        _binding=null
    }







}