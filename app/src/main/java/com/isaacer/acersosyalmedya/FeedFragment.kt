package com.isaacer.acersosyalmedya

import android.os.Bundle
import android.text.Layout.Directions
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.PopupMenu
import androidx.navigation.Navigation
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.isaacer.acersosyalmedya.databinding.FragmentFeedBinding
import com.isaacer.acersosyalmedya.databinding.FragmentKullaniciGirisiBinding



class FeedFragment : Fragment(),PopupMenu.OnMenuItemClickListener{

    private var _binding: FragmentFeedBinding? = null
    // This property is only valid between onCreateView and
// onDestroyView.
    private val binding get() = _binding!!
    private lateinit var popup:PopupMenu// tek seferde popmenuyu sınıf seviyesinde bir değişken olarak tanımladım.farklı fonksiyonlardanda erişebilirm ben buna.farklı yerlerdede kullanabilirim
    private lateinit var auth:FirebaseAuth
    private lateinit var db:FirebaseFirestore
    val postList: ArrayList<Post> = arrayListOf()
    private  var adapter:PostAdapter?=null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth=Firebase.auth
        db=Firebase.firestore
        firestoreverilerial()
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentFeedBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.floatingActionButton2.setOnClickListener { floatbutonatikandi(it) }
        popup=PopupMenu(requireContext(),binding.floatingActionButton2)
        val inflater=popup.menuInflater
        inflater.inflate(R.menu.my_popup_menu,popup.menu)
        popup.setOnMenuItemClickListener(this)



        adapter=PostAdapter(postList)
        binding.Recyclerviewwww.layoutManager=LinearLayoutManager(requireContext())
        binding.Recyclerviewwww.adapter=adapter






    }
    fun floatbutonatikandi(view:View){
        popup.show()
    }



    private fun firestoreverilerial(){

         //burada zaten errror die bir hata mesajı verilio bunun için fairlistener demene gerekyok yani bunu eklmene gerek yok
        db.collection("posts").addSnapshotListener { value, error ->

            if(error!=null){
                Toast.makeText(requireContext(),error.localizedMessage,Toast.LENGTH_LONG).show()
            }else{
                if (value!=null){
                    if (!value.isEmpty){
                        //boş deilse
                        postList.clear()

                        val documents=value.documents
                        for(document in documents){//her bir dokümanı tek tek dolaşıorum.
                            val comment=document.get("comment") as String
                            val email=document.get("email")  as String
                            val downloadUrl=document.get("downloadUrl") as String
                            val post=Post(email,comment,downloadUrl)
                            postList.add(post)
                        }
                        adapter?.notifyDataSetChanged()//adaptörü uyar bana yeni veri geldi

                    }
                }
            }
        }



    }




    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onMenuItemClick(item: MenuItem?): Boolean {
   if(item?.itemId==R.id.yuklemeItem){
       val action=FeedFragmentDirections.actionFeedFragmentToYuklemeFragment()
       Navigation.findNavController(requireView()).navigate(action)

   }else if(item?.itemId==R.id.cıkısItem){
       //çıkış yapma işlemini yapıcaz.
       val action=FeedFragmentDirections.actionFeedFragmentToKullaniciGirisi()
       Navigation.findNavController(requireView()).navigate(action)
   }
        return  true
    }

}
