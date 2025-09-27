package com.myapp.presentation.ui.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowWidthSizeClass
import coil3.compose.AsyncImage
import com.myapp.R
import com.myapp.framework.database.entity.UserEntity
import com.myapp.presentation.theme.Black
import com.myapp.presentation.theme.Green
import com.myapp.presentation.theme.Grey
import com.myapp.presentation.theme.Purple40
import com.myapp.presentation.theme.Red
import com.myapp.presentation.theme.White
import com.myapp.presentation.ui.viewModel.UserViewModel
import com.myapp.presentation.utils.Const.toast
import com.myapp.presentation.utils.Resources
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserListScreen(
    windowWidthSizeClass: WindowWidthSizeClass,
    viewModel: UserViewModel = hiltViewModel(),
    gotoManageUserScreen: (id: Int) -> Unit
) {

    val context = LocalContext.current

    val usersFlow = viewModel.usersFlow.collectAsStateWithLifecycle()
    val userFlow = viewModel.userFlow.collectAsStateWithLifecycle()

    val column =
        remember { mutableIntStateOf(if (windowWidthSizeClass == WindowWidthSizeClass.COMPACT) 1 else 2) }

    val swipedItem = remember { mutableIntStateOf(-1) }

    val showDialog = remember { mutableStateOf(false) }
    val deleteUser = remember { mutableStateOf<UserEntity?>(null) }

    userFlow.value?.let {
        when (it) {
            is Resources.Loading -> {}

            is Resources.Success -> {

                deleteUser.value = null

                viewModel.fetchUsers()

                context.toast(it.data)
                viewModel.clearFlow()
            }

            is Resources.Failed -> {

                deleteUser.value = null

                context.toast(it.message)
                viewModel.clearFlow()
            }
        }
    }

    deleteUser.value?.let {
        if (showDialog.value) {
            AlertDialog(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                containerColor = White,
                onDismissRequest = {
                    showDialog.value = false
                },
                properties = DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                    usePlatformDefaultWidth = true,
                    securePolicy = SecureFlagPolicy.SecureOn
                ),
                title = {
                    Text(
                        text = stringResource(
                            R.string.user_delete_confirm_msg,
                            deleteUser.value?.name ?: ""
                        ),
                        style = TextStyle(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Normal,
                            color = Black
                        )
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            deleteUser.value?.let { user -> viewModel.deleteUser(user.id) }

                            showDialog.value = false
                        }
                    ) {
                        Text(
                            text = "Yes",
                            style = TextStyle(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Purple40
                            )
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            deleteUser.value = null
                            showDialog.value = false
                        }
                    ) {
                        Text(
                            text = "No",
                            style = TextStyle(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Purple40
                            )
                        )
                    }
                }
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.fetchUsers()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        containerColor = White,
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier
                    .fillMaxWidth(),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = White
                ),
                title = {
                    Text(
                        text = "Users",
                        style = TextStyle(
                            fontSize = 17.sp,
                            color = Purple40,
                            fontWeight = FontWeight.Medium
                        )
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            gotoManageUserScreen(0)
                        }
                    ) {
                        Icon(
                            modifier = Modifier
                                .size(40.dp),
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add User",
                            tint = Purple40
                        )
                    }
                }
            )

        }
    ) { innerPadding ->

        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val (refLoader,
                refUsers,
                refEmpty) = createRefs()

            usersFlow.value?.let {
                when (it) {
                    is Resources.Loading -> CircularProgressIndicator(
                        modifier = Modifier
                            .constrainAs(refLoader) {
                                start.linkTo(parent.start)
                                top.linkTo(parent.top)
                                end.linkTo(parent.end)
                                bottom.linkTo(parent.bottom)
                            }
                    )

                    is Resources.Success -> LazyVerticalGrid(
                        modifier = Modifier
                            .constrainAs(refUsers) {
                                start.linkTo(parent.start)
                                top.linkTo(parent.top)
                                end.linkTo(parent.end)
                                bottom.linkTo(parent.bottom)
                                width = Dimension.fillToConstraints
                                height = Dimension.fillToConstraints
                            }
                            .padding(innerPadding)
                            .background(White),
                        columns = GridCells.Fixed(column.intValue)
                    ) {
                        (items(it.data.size) { index ->
                            val user = it.data[index]

                            var offsetX by remember { mutableFloatStateOf(0f) }

                            LaunchedEffect(swipedItem.intValue) {
                                if (swipedItem.intValue != index) {
                                    offsetX = 0f
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .padding(
                                        top = if (index == 0) 3.dp else 0.dp,
                                        bottom = 20.dp
                                    )
                                    .fillMaxWidth()
                                    .pointerInput(Unit) {
                                        detectHorizontalDragGestures(
                                            onDragStart = {
                                                swipedItem.intValue = index
                                            },
                                        ) { _, dragAmount ->
                                            offsetX = (offsetX + dragAmount).coerceIn(-300f, 0f)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                // Actions
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 20.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(
                                        onClick = {
                                            swipedItem.intValue = -1
                                            offsetX = 0f

                                            gotoManageUserScreen(user.id)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit User",
                                            tint = Green
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            swipedItem.intValue = -1
                                            offsetX = 0f

                                            deleteUser.value = user
                                            showDialog.value = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete User",
                                            tint = Red
                                        )
                                    }
                                }


                                // Main Content
                                ElevatedCard(
                                    modifier = Modifier
                                        .padding(
                                            horizontal = 20.dp
                                        )
                                        .offset { IntOffset(offsetX.roundToInt(), 0) }
                                        .fillMaxWidth(),
                                    colors = CardDefaults.elevatedCardColors(
                                        containerColor = White
                                    )
                                ) {
                                    ConstraintLayout(
                                        modifier = Modifier
                                            .padding(7.dp)
                                            .fillMaxWidth()
                                            .wrapContentHeight()
                                    ) {

                                        val (
                                            refImage,
                                            refName,
                                            refEmailId
                                        ) = createRefs()

                                        OutlinedCard(
                                            modifier = Modifier
                                                .constrainAs(refImage) {
                                                    start.linkTo(parent.start)
                                                    top.linkTo(parent.top)
                                                    bottom.linkTo(parent.bottom)
                                                }
                                                .width(60.dp)
                                                .height(60.dp),
                                            shape = RoundedCornerShape(30.dp),
                                            border = BorderStroke(
                                                width = 0.5.dp,
                                                color = Purple40
                                            ),
                                            colors = CardDefaults.outlinedCardColors(
                                                containerColor = White
                                            )
                                        ) {
                                            AsyncImage(
                                                modifier = Modifier
                                                    .fillMaxSize(),
                                                model = user.image,
                                                contentDescription = "Profile image",
                                                contentScale = ContentScale.Crop
                                            )
                                        }

                                        Text(
                                            modifier = Modifier
                                                .constrainAs(refName) {
                                                    start.linkTo(refImage.end, 10.dp)
                                                    top.linkTo(refImage.top, 3.dp)
                                                    end.linkTo(parent.end)
                                                    width = Dimension.fillToConstraints
                                                },
                                            text = user.name,
                                            style = TextStyle(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Purple40
                                            ),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Text(
                                            modifier = Modifier
                                                .constrainAs(refEmailId) {
                                                    start.linkTo(refImage.end, 10.dp)
                                                    top.linkTo(refName.bottom, 3.dp)
                                                    end.linkTo(parent.end)
                                                    width = Dimension.fillToConstraints
                                                },
                                            text = user.emailId,
                                            style = TextStyle(
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Grey
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                    }
                                }
                            }
                        })
                    }

                    is Resources.Failed -> Text(
                        modifier = Modifier
                            .constrainAs(refEmpty) {
                                start.linkTo(parent.start)
                                top.linkTo(parent.top)
                                end.linkTo(parent.end)
                                bottom.linkTo(parent.bottom)
                            },
                        text = it.message,
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Normal,
                            color = Grey
                        )
                    )
                }
            }
        }
    }
}