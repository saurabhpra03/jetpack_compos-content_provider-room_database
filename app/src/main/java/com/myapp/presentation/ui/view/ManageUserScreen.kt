package com.myapp.presentation.ui.view

import android.content.Intent
import android.net.Uri
import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.myapp.R
import com.myapp.framework.database.entity.UserEntity
import com.myapp.presentation.theme.Black
import com.myapp.presentation.theme.Purple40
import com.myapp.presentation.theme.Red
import com.myapp.presentation.theme.White
import com.myapp.presentation.ui.viewModel.UserViewModel
import com.myapp.presentation.utils.Const.toast
import com.myapp.presentation.utils.Resources

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageUserScreen(
    id: Int,
    viewModel: UserViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val userEntityFlow = viewModel.userEntityFlow.collectAsStateWithLifecycle()
    if (id > 0){
        viewModel.getUser(id)
    }

    val userFlow = viewModel.userFlow.collectAsStateWithLifecycle()

    val imageUri = rememberSaveable { mutableStateOf<Uri?>(null) }
    val pickMedia = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flag)
            imageUri.value = it
        }
    }

    val name = rememberSaveable { mutableStateOf("") }
    val errorName = rememberSaveable { mutableStateOf("") }

    val emailId = rememberSaveable { mutableStateOf("") }
    val errorEmailId = rememberSaveable { mutableStateOf("") }

    val isLoading = rememberSaveable { mutableStateOf(false) }

    userEntityFlow.value?.let {
        when(it){
            is Resources.Loading -> isLoading.value = true

            is Resources.Success -> {
                imageUri.value = it.data.image
                name.value = it.data.name
                emailId.value = it.data.emailId

                isLoading.value = false

                viewModel.clearFlow()
            }

            is Resources.Failed -> {
                isLoading.value = false

                context.toast(it.message)
                viewModel.clearFlow()
            }
        }
    }



    userFlow.value?.let {
        when (it) {
            is Resources.Loading -> isLoading.value = true

            is Resources.Success -> {
                isLoading.value = false
                context.toast(it.data)
                onBack()
                viewModel.clearFlow()
            }

            is Resources.Failed -> {
                isLoading.value = false
                context.toast(it.message)
                viewModel.clearFlow()
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(White),
        containerColor = White,
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier
                    .fillMaxWidth(),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = White
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack
                    ) {
                        Icon(
                            modifier = Modifier
                                .size(40.dp),
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Back Navigation Arrow",
                            tint = Purple40
                        )
                    }
                },
                title = {
                    Text(
                        text = if(id == 0) "Add" else "Update",
                        style = TextStyle(
                            fontSize = 17.sp,
                            color = Purple40,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            )
        }
    ) { innerPadding ->

        ConstraintLayout(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(30.dp)
        ) {
            val (
                refImage,
                refUploadImg,
                refName,
                refNameError,
                refEmailId,
                refEmailIdError,
                refSave,
                refLoader) = createRefs()

            OutlinedCard(
                modifier = Modifier
                    .constrainAs(refImage) {
                        start.linkTo(parent.start)
                        top.linkTo(parent.top, 20.dp)
                        end.linkTo(parent.end)
                    }
                    .width(100.dp)
                    .height(100.dp),
                shape = RoundedCornerShape(50.dp),
                border = BorderStroke(
                    width = 0.5.dp,
                    color = Purple40
                ),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = White
                )
            ) {
                imageUri.value?.let {
                    AsyncImage(
                        modifier = Modifier
                            .fillMaxSize(),
                        model = imageUri.value,
                        contentDescription = "Profile image",
                        contentScale = ContentScale.Crop
                    )
                }
            }

            ElevatedCard(
                modifier = Modifier
                    .constrainAs(refUploadImg) {
                        start.linkTo(refImage.start, 70.dp)
                        top.linkTo(refImage.top, 60.dp)
                    }
                    .width(40.dp)
                    .height(40.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = Purple40
                ),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 7.dp
                ),
                onClick = {
                    pickMedia.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                Box(
                    modifier = Modifier
                        .padding(5.dp)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier
                            .size(30.dp),
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Image options",
                        tint = White
                    )
                }
            }

            OutlinedTextField(
                modifier = Modifier
                    .constrainAs(refName) {
                        start.linkTo(parent.start)
                        top.linkTo(refUploadImg.bottom, 30.dp)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    },
                value = name.value,
                onValueChange = {
                    name.value = it
                    errorName.value = ""
                },
                textStyle = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    color = Black
                ),
                label = {
                    Text(
                        stringResource(R.string.name),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        )
                    )
                },
                maxLines = 1,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Next
                )
            )

            Text(
                modifier = Modifier
                    .constrainAs(refNameError) {
                        start.linkTo(parent.start)
                        top.linkTo(refName.bottom, 3.dp)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    },
                text = errorName.value,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Red
                )
            )

            OutlinedTextField(
                modifier = Modifier
                    .constrainAs(refEmailId) {
                        start.linkTo(parent.start)
                        top.linkTo(refNameError.bottom, 20.dp)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    },
                value = emailId.value,
                onValueChange = {
                    emailId.value = it
                    errorEmailId.value = ""
                },
                textStyle = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    color = Black
                ),
                label = {
                    Text(
                        text = stringResource(R.string.email_id),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        )
                    )
                },
                maxLines = 1,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Done
                )
            )

            Text(
                modifier = Modifier
                    .constrainAs(refEmailIdError) {
                        start.linkTo(parent.start)
                        top.linkTo(refEmailId.bottom, 3.dp)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    },
                text = errorEmailId.value,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Red
                )
            )

            Button(
                modifier = Modifier
                    .constrainAs(refSave) {
                        start.linkTo(parent.start)
                        top.linkTo(refEmailIdError.bottom, 30.dp)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    },
                onClick = {
                    when {
                        imageUri.value == null -> context.toast(context.getString(R.string.empty_image))
                        name.value.trim().isBlank() -> errorName.value =
                            context.getString(R.string.empty_name)

                        emailId.value.trim().isBlank() -> errorEmailId.value =
                            context.getString(R.string.empty_email_id)

                        !Patterns.EMAIL_ADDRESS.matcher(emailId.value.trim())
                            .matches() -> errorEmailId.value =
                            context.getString(R.string.invalid_email_id)

                        else -> {
                            val userEntity = UserEntity(
                                id = id,
                                image = imageUri.value!!,
                                name = name.value,
                                emailId = emailId.value
                            )

                            if (id == 0) viewModel.addUser(userEntity) else viewModel.updateUser(userEntity)
                        }
                    }

                }
            ) {
                Text(
                    text = stringResource(R.string.save),
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal
                    )
                )
            }

            AnimatedVisibility(
                modifier = Modifier
                    .constrainAs(refLoader) {
                        start.linkTo(parent.start)
                        top.linkTo(parent.top)
                        end.linkTo(parent.end)
                        bottom.linkTo(parent.bottom)
                    },
                visible = isLoading.value
            ) {
                CircularProgressIndicator()
            }
        }
    }
}